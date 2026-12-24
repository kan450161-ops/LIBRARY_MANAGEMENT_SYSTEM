package com.project.borrow.event;

import java.time.LocalDate;

public record BorrowNotificationEvent(
        String eventId,
        Long borrowRecordId,
        Long userId,
        LocalDate borrowDate,
        LocalDate dueDate,
        Integer itemCount,
        String title,
        String message
) {
}
