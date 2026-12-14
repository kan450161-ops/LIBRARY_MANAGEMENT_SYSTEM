package com.project.borrow.dto;

import com.project.borrow.entity.BorrowRecord;
import com.project.borrow.entity.BorrowStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BorrowRecordResponse(
        Long id,
        Long userId,
        Long handledBy,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate,
        BorrowStatus status,
        String note,
        LocalDateTime createdAt,
        List<BorrowItemResponse> items
) {
    public static BorrowRecordResponse from(BorrowRecord record) {
        return new BorrowRecordResponse(
                record.getId(),
                record.getUserId(),
                record.getHandledBy(),
                record.getBorrowDate(),
                record.getDueDate(),
                record.getReturnDate(),
                record.getStatus(),
                record.getNote(),
                record.getCreatedAt(),
                record.getItems().stream().map(BorrowItemResponse::from).toList()
        );
    }
}
