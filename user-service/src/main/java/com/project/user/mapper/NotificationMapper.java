package com.project.user.mapper;

import com.project.user.dto.NotificationRequest;
import com.project.user.dto.NotificationResponse;
import com.project.user.entity.Notification;
import com.project.user.entity.User;
import com.project.user.enums.NotificationStatus;

public class NotificationMapper {

    // Convert request into Notification entity.
    public static Notification toEntity(
            NotificationRequest request,
            User user) {

        return Notification.builder()
                .user(user)
                .title(request.title())
                .message(request.message())
                .type(request.type())
                .status(NotificationStatus.PENDING)
                .read(false)
                .build();
    }

    // Convert entity into response DTO.
    public static NotificationResponse toResponse(
            Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getUser().getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getStatus(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}