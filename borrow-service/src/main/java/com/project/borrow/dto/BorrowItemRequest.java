package com.project.borrow.dto;

import jakarta.validation.constraints.NotNull;

public record BorrowItemRequest(
        @NotNull(message = "bookId không được để trống")
        Long bookId,

        @NotNull(message = "bookCopyId không được để trống")
        Long bookCopyId
) {
}
