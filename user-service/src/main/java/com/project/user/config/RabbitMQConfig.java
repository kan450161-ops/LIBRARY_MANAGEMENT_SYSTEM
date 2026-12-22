package com.project.user.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.policy.SimpleRetryPolicy;

import java.util.HashMap;
import java.util.Map;

/**
 * Cấu hình hạ tầng RabbitMQ cho User Service (Consumer):
 * - DirectExchange & Queue chính (durable) để nhận sự kiện tạo phiếu mượn.
 * - Dead Letter Exchange (DLX) & Dead Letter Queue (DLQ) để giữ lại message lỗi.
 * - Jackson2JsonMessageConverter hỗ trợ LocalDate và không phụ thuộc class của Producer.
 * - Retry giới hạn cho lỗi tạm thời; reject không requeue cho lỗi dữ liệu không hợp lệ.
 */
@Configuration
public class RabbitMQConfig {

    @Value("${app.rabbitmq.exchanges.borrow:library.borrow.exchange}")
    private String borrowExchangeName;

    @Value("${app.rabbitmq.queues.notification:library.notification.queue}")
    private String notificationQueueName;

    @Value("${app.rabbitmq.routing-keys.borrow-created:borrow.created}")
    private String borrowCreatedRoutingKey;

    @Value("${app.rabbitmq.dlx.borrow:library.borrow.dlx}")
    private String borrowDlxName;

    @Value("${app.rabbitmq.dlq.notification:library.notification.dlq}")
    private String notificationDlqName;

    @Value("${app.rabbitmq.routing-keys.borrow-created-dlq:borrow.created.dlq}")
    private String borrowCreatedDlqRoutingKey;

    @Value("${app.rabbitmq.retry.max-attempts:3}")
    private int maxAttempts;

    @Value("${app.rabbitmq.retry.initial-interval-ms:1000}")
    private long initialIntervalMs;

    @Value("${app.rabbitmq.retry.multiplier:2.0}")
    private double multiplier;

    @Value("${app.rabbitmq.retry.max-interval-ms:5000}")
    private long maxIntervalMs;

    @Bean
    public DirectExchange borrowExchange() {
        return new DirectExchange(borrowExchangeName, true, false);
    }

    @Bean
    public DirectExchange borrowDeadLetterExchange() {
        return new DirectExchange(borrowDlxName, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        // Khi message bị reject (không requeue), RabbitMQ sẽ chuyển sang DLX/DLQ
        return QueueBuilder.durable(notificationQueueName)
                .withArgument("x-dead-letter-exchange", borrowDlxName)
                .withArgument("x-dead-letter-routing-key", borrowCreatedDlqRoutingKey)
                .build();
    }

    @Bean
    public Queue notificationDeadLetterQueue() {
        return QueueBuilder.durable(notificationDlqName).build();
    }

    @Bean
    public Binding borrowCreatedBinding(Queue notificationQueue, DirectExchange borrowExchange) {
        return BindingBuilder.bind(notificationQueue)
                .to(borrowExchange)
                .with(borrowCreatedRoutingKey);
    }

    @Bean
    public Binding borrowCreatedDlqBinding(
            Queue notificationDeadLetterQueue,
            DirectExchange borrowDeadLetterExchange) {
        return BindingBuilder.bind(notificationDeadLetterQueue)
                .to(borrowDeadLetterExchange)
                .with(borrowCreatedDlqRoutingKey);
    }

    /**
     * Dùng ObjectMapper riêng cho RabbitMQ để không ảnh hưởng cấu hình JSON của REST API.
     * - Đăng ký JavaTimeModule để deserialize LocalDate/LocalDateTime từ chuỗi ISO-8601.
     * - Bỏ qua các trường JSON chưa khai báo (an toàn khi Producer thêm field mới).
     * - TypePrecedence.INFERRED: suy luận kiểu đích từ tham số @RabbitListener, không phụ thuộc __TypeId__ của Producer.
     */
    @Bean
    public MessageConverter rabbitMessageConverter() {
        ObjectMapper rabbitObjectMapper = new ObjectMapper();
        rabbitObjectMapper.registerModule(new JavaTimeModule());
        rabbitObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        rabbitObjectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(rabbitObjectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    /**
     * Retry có phân loại lỗi:
     * - Không retry với AmqpRejectAndDontRequeueException, MessageConversionException, IllegalArgumentException
     *   (chuyển thẳng sang DLQ thông qua RejectAndDontRequeueRecoverer).
     * - Retry tối đa {@code maxAttempts} lần với backoff tăng dần cho lỗi hệ thống tạm thời (ví dụ: DB chập chờn).
     * - Hết số lần retry thì reject không requeue để vào DLQ, tránh lặp vô hạn.
     */
    @Bean
    public MethodInterceptor rabbitRetryInterceptor() {
        Map<Class<? extends Throwable>, Boolean> retryableExceptions = new HashMap<>();
        retryableExceptions.put(AmqpRejectAndDontRequeueException.class, false);
        retryableExceptions.put(MessageConversionException.class, false);
        retryableExceptions.put(IllegalArgumentException.class, false);

        // defaultValue = true: các exception còn lại (như lỗi kết nối DB tạm thời) sẽ được retry có giới hạn
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(maxAttempts, retryableExceptions, true, true);

        return RetryInterceptorBuilder.stateless()
                .retryPolicy(retryPolicy)
                .backOffOptions(initialIntervalMs, multiplier, maxIntervalMs)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter rabbitMessageConverter,
            MethodInterceptor rabbitRetryInterceptor) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(rabbitMessageConverter);
        factory.setDefaultRequeueRejected(false);
        factory.setAdviceChain(rabbitRetryInterceptor);
        return factory;
    }
}
