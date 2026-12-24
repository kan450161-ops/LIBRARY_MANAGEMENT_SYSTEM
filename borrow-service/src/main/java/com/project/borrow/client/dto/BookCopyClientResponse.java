package com.project.borrow.client.dto;

import java.time.LocalDateTime;

public record BookCopyClientResponse(
        Long id,
        Long bookId,
        String bookTitle,
        String barcode,
        String status,
        String shelfLocation,
        LocalDateTime createdAt
) {
}
