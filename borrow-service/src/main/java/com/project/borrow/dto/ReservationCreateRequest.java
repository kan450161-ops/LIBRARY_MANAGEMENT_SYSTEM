package com.project.borrow.dto;

import jakarta.validation.constraints.NotNull;

public record ReservationCreateRequest(
        @NotNull(message = "userId không được để trống")
        Long userId,

        @NotNull(message = "bookId không được để trống")
        Long bookId,

        String note
) {
}
