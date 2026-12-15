package com.project.borrow.dto;

import com.project.borrow.entity.BorrowItemStatus;
import jakarta.validation.constraints.NotNull;

public record ReturnItemRequest(
        @NotNull(message = "borrowItemId không được để trống")
        Long borrowItemId,

        @NotNull(message = "status không được để trống")
        BorrowItemStatus status,

        String conditionNote
) {
}
