package com.project.user.messaging;

import com.project.user.dto.NotificationResponse;
import com.project.user.dto.event.BorrowCreatedEvent;
import com.project.user.exception.ResourceNotFoundException;
import com.project.user.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Consumer lắng nghe sự kiện tạo phiếu mượn từ RabbitMQ và lưu thông báo vào MySQL.
 *
 * <p>Phân loại lỗi:
 * <ul>
 *   <li>Lỗi dữ liệu không hợp lệ (thiếu field bắt buộc, userId không tồn tại):
 *       ném {@link AmqpRejectAndDontRequeueException} để chuyển thẳng vào DLQ, không retry.</li>
 *   <li>Trùng {@code eventId} (race condition ở unique constraint DB):
 *       bắt {@link DataIntegrityViolationException} ngoài transaction, kiểm tra lại
 *       {@code existsByEventId} để bỏ qua an toàn và ACK message.</li>
 *   <li>Lỗi hệ thống tạm thời (ví dụ mất kết nối MySQL):
 *       ném tiếp exception để Spring Retry thực hiện retry có giới hạn trước khi chuyển DLQ.</li>
 * </ul>
 */
@Slf4j
@Component
public class BorrowEventConsumer {

    private static final int MAX_EVENT_ID_LENGTH = 100;

    private final NotificationService notificationService;

    public BorrowEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(
            queues = "${app.rabbitmq.queues.notification:library.notification.queue}",
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleBorrowCreated(BorrowCreatedEvent event) {
        validateEvent(event);

        log.info("Nhận sự kiện BorrowCreatedEvent: eventId={}, borrowRecordId={}, userId={}",
                event.eventId(), event.borrowRecordId(), event.userId());

        try {
            // Transaction bên trong createFromBorrowEvent() commit xong mới quay về đây để RabbitMQ gửi ACK
            Optional<NotificationResponse> saved = notificationService.createFromBorrowEvent(event);
            saved.ifPresent(response -> log.info(
                    "Đã lưu thông báo id={} từ eventId={} cho userId={}",
                    response.id(), event.eventId(), event.userId()));
        } catch (ResourceNotFoundException ex) {
            // userId không tồn tại: retry cũng không tự tạo user -> đưa thẳng vào DLQ
            log.warn("Không thể lưu thông báo cho eventId={}: {} -> chuyển sang DLQ",
                    event.eventId(), ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        } catch (DataIntegrityViolationException ex) {
            // Xử lý race condition khi 2 luồng cùng ghi 1 eventId vào MySQL
            if (notificationService.existsByEventId(event.eventId().trim())) {
                log.info("Bỏ qua sự kiện trùng (unique constraint) eventId={}", event.eventId());
                return;
            }
            // Ràng buộc khác (không phải trùng eventId): lỗi dữ liệu -> chuyển DLQ
            log.error("Lỗi ràng buộc dữ liệu không mong muốn với eventId={}: {}",
                    event.eventId(), ex.getMessage());
            throw new AmqpRejectAndDontRequeueException("Lỗi ràng buộc dữ liệu khi lưu thông báo", ex);
        }
    }

    private void validateEvent(BorrowCreatedEvent event) {
        if (event == null) {
            throw new AmqpRejectAndDontRequeueException("Message BorrowCreatedEvent bị rỗng (null)");
        }
        if (event.eventId() == null || event.eventId().isBlank()) {
            throw new AmqpRejectAndDontRequeueException("Thiếu trường bắt buộc: eventId");
        }
        if (event.eventId().trim().length() > MAX_EVENT_ID_LENGTH) {
            throw new AmqpRejectAndDontRequeueException(
                    "Trường eventId vượt quá độ dài tối đa " + MAX_EVENT_ID_LENGTH + " ký tự");
        }
        if (event.borrowRecordId() == null || event.borrowRecordId() <= 0) {
            throw new AmqpRejectAndDontRequeueException("Trường borrowRecordId không hợp lệ");
        }
        if (event.userId() == null || event.userId() <= 0) {
            throw new AmqpRejectAndDontRequeueException("Trường userId không hợp lệ");
        }
    }
}
