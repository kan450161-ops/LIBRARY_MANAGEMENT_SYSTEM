package com.project.borrow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record BorrowCreateRequest(
        @NotNull(message = "userId không được để trống")
        Long userId,

        Long handledBy,

        LocalDate dueDate,

        String note,

        @NotEmpty(message = "Danh sách sách mượn không được rỗng")
        @Valid
        List<BorrowItemRequest> items
) {
}
