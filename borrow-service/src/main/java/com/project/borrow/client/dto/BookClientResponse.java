package com.project.borrow.client.dto;

public record BookClientResponse(
        Long id,
        String isbn,
        String title
) {
}
