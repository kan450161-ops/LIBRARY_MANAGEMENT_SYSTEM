package com.project.borrow.client.dto;

public record BookCopyUpdateRequest(
        Long bookId,
        String barcode,
        String status,
        String shelfLocation
) {
}
