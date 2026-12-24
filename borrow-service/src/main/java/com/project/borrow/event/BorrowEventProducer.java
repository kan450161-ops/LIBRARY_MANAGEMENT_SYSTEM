package com.project.borrow.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BorrowEventProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchangeName;

    @Value("${rabbitmq.routing-key}")
    private String routingKey;

    public void publishNotification(BorrowNotificationEvent event) {
        log.info("Sending RabbitMQ event [eventId={}, userId={}, borrowRecordId={}]",
                event.eventId(), event.userId(), event.borrowRecordId());
        try {
            rabbitTemplate.convertAndSend(exchangeName, routingKey, event);
        } catch (Exception ex) {
            log.error("Failed to publish RabbitMQ event [eventId={}, borrowRecordId={}]: {}",
                    event.eventId(), event.borrowRecordId(), ex.getMessage());
        }
    }
}
