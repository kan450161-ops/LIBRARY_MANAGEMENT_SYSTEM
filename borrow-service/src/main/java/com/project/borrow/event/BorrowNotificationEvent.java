package com.project.borrow.event;

import java.time.LocalDateTime;

public record BorrowNotificationEvent(
        Long userId,
        Long borrowRecordId,
        String notificationType,
        String title,
        String message,
        LocalDateTime createdAt
) {
}
