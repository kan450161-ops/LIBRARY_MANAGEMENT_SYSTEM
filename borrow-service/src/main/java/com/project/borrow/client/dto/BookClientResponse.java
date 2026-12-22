package com.project.borrow.client.dto;

public record BookClientResponse(
        Long id,
        String title,
        String isbn,
        String status
) {
}
