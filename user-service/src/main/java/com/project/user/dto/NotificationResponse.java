package com.project.user.dto;

import com.project.user.enums.NotificationType;
import com.project.user.enums.NotificationStatus;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long userId,
        String title,
        String message,
        NotificationType type,
        NotificationStatus status,
        boolean read,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {
}
