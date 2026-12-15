package com.project.user.service;

import com.project.user.dto.NotificationRequest;
import com.project.user.dto.NotificationResponse;
import com.project.user.entity.Notification;
import com.project.user.entity.User;
import com.project.user.exception.ResourceNotFoundException;
import com.project.user.mapper.NotificationMapper;
import com.project.user.repository.NotificationRepository;
import com.project.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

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