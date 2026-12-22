package com.project.user.service;

import com.project.user.dto.NotificationRequest;
import com.project.user.dto.NotificationResponse;
import com.project.user.dto.event.BorrowCreatedEvent;
import com.project.user.entity.Notification;
import com.project.user.entity.User;
import com.project.user.enums.NotificationStatus;
import com.project.user.enums.NotificationType;
import com.project.user.exception.ResourceNotFoundException;
import com.project.user.mapper.NotificationMapper;
import com.project.user.repository.NotificationRepository;
import com.project.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // CREATE: Save notifications from REST API or future RabbitMQ events.
    public NotificationResponse createNotification(
            NotificationRequest request) {

        User user = findUserById(request.userId());

        Notification notification =
                NotificationMapper.toEntity(request, user);

        return NotificationMapper.toResponse(
                notificationRepository.save(notification));
    }

    /**
     * Lưu thông báo từ sự kiện RabbitMQ {@link BorrowCreatedEvent}.
     *
     * <p>Luồng idempotency:
     * <ul>
     *   <li>Bước 1: Kiểm tra nhanh {@code existsByEventId} để bỏ qua sớm message trùng.</li>
     *   <li>Bước 2: Gọi {@code saveAndFlush} để kích hoạt unique constraint {@code event_id} ngay trong transaction;
     *       nếu xảy ra race condition giữa 2 consumer đồng thời, {@code DataIntegrityViolationException}
     *       sẽ được ném ra và xử lý ở {@code BorrowEventConsumer} (ngoài transaction này) để tránh
     *       lỗi {@code UnexpectedRollbackException}.</li>
     * </ul>
     *
     * <p>Trạng thái được giữ là {@link NotificationStatus#PENDING} vì hệ thống mới chỉ lưu bản ghi thông báo
     * vào cơ sở dữ liệu, chưa thực hiện gửi email/push/SMS tới người dùng.
     */
    public Optional<NotificationResponse> createFromBorrowEvent(BorrowCreatedEvent event) {
        String normalizedEventId = event.eventId().trim();
        if (notificationRepository.existsByEventId(normalizedEventId)) {
            log.info("Bỏ qua sự kiện trùng eventId={} (borrowRecordId={})",
                    normalizedEventId, event.borrowRecordId());
            return Optional.empty();
        }

        User user = findUserById(event.userId());

        String title = (event.title() != null && !event.title().isBlank())
                ? event.title().trim()
                : "Mượn sách thành công";
        if (title.length() > 255) {
            title = title.substring(0, 255);
        }

        String message = (event.message() != null && !event.message().isBlank())
                ? event.message().trim()
                : buildDefaultBorrowMessage(event);

        Notification notification = Notification.builder()
                .user(user)
                .eventId(event.eventId().trim())
                .title(title)
                .message(message)
                .type(NotificationType.BORROW_CREATED)
                .status(NotificationStatus.PENDING)
                .read(false)
                .build();

        // saveAndFlush đảm bảo ràng buộc unique ở DB được kiểm tra trước khi thoát method/transaction
        Notification saved = notificationRepository.saveAndFlush(notification);
        return Optional.of(NotificationMapper.toResponse(saved));
    }

    @Transactional(readOnly = true)
    public boolean existsByEventId(String eventId) {
        return notificationRepository.existsByEventId(eventId);
    }

    private String buildDefaultBorrowMessage(BorrowCreatedEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("Phiếu mượn #").append(event.borrowRecordId()).append(" đã được tạo thành công");
        if (event.itemCount() != null && event.itemCount() > 0) {
            sb.append(" (").append(event.itemCount()).append(" cuốn sách)");
        }
        sb.append(".");
        if (event.dueDate() != null) {
            sb.append(" Hạn trả: ").append(event.dueDate()).append(".");
        }
        return sb.toString();
    }

    // READ: Retrieve all notifications.
    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotifications() {

        return notificationRepository.findAll()
                .stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    // READ: Retrieve a notification by ID.
    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {

        return NotificationMapper.toResponse(
                findNotificationById(id));
    }

    // READ: Retrieve notifications belonging to a specific user.
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByUserId(
            Long userId) {

        findUserById(userId);

        return notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    // Count unread notifications for the frontend notification badge.
    @Transactional(readOnly = true)
    public long countUnreadNotifications(Long userId) {

        findUserById(userId);

        return notificationRepository
                .countByUser_IdAndReadFalse(userId);
    }

    // UPDATE: Modify notification content without changing its recipient.
    public NotificationResponse updateNotification(
            Long id,
            NotificationRequest request) {

        Notification notification = findNotificationById(id);

        if (!notification.getUser().getId().equals(request.userId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Không được thay đổi người nhận thông báo");
        }

        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setType(request.type());

        return NotificationMapper.toResponse(
                notificationRepository.save(notification));
    }

    // Mark a notification as read.
    // Repeated requests preserve the original read timestamp.
    public NotificationResponse markAsRead(Long id) {

        Notification notification = findNotificationById(id);

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());

            notificationRepository.save(notification);
        }

        return NotificationMapper.toResponse(notification);
    }

    // DELETE: Remove an existing notification.
    public void deleteNotification(Long id) {

        Notification notification = findNotificationById(id);

        notificationRepository.delete(notification);
    }

    private Notification findNotificationById(Long id) {

        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy thông báo với ID: " + id));
    }

    private User findUserById(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy người dùng với ID: " + userId));
    }
}