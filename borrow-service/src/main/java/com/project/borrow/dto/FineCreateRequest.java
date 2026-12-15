package com.project.borrow.dto;

import com.project.borrow.entity.FineReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record FineCreateRequest(
        @NotNull(message = "borrowRecordId không được để trống")
        Long borrowRecordId,

        Long borrowItemId,

        @NotNull(message = "amount không được để trống")
        @Positive(message = "amount phải lớn hơn 0")
        BigDecimal amount,

        @NotNull(message = "reason không được để trống")
        FineReason reason
) {
}
