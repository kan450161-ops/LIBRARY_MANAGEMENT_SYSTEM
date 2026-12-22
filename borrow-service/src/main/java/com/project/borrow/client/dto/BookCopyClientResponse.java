package com.project.borrow.client.dto;

public record BookCopyClientResponse(
        Long id,
        Long bookId,
        String barcode,
        String status
) {
}
