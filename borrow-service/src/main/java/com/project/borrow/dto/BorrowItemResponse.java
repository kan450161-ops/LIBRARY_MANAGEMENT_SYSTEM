package com.project.borrow.dto;

import com.project.borrow.entity.BorrowItem;
import com.project.borrow.entity.BorrowItemStatus;

import java.time.LocalDate;

public record BorrowItemResponse(
        Long id,
        Long bookId,
        Long bookCopyId,
        BorrowItemStatus status,
        LocalDate returnDate,
        String conditionNote
) {
    public static BorrowItemResponse from(BorrowItem item) {
        return new BorrowItemResponse(
                item.getId(),
                item.getBookId(),
                item.getBookCopyId(),
                item.getStatus(),
                item.getReturnDate(),
                item.getConditionNote()
        );
    }
}
