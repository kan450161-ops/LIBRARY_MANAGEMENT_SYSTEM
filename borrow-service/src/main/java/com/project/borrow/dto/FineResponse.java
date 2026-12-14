package com.project.borrow.dto;

import com.project.borrow.entity.Fine;
import com.project.borrow.entity.FineReason;
import com.project.borrow.entity.FineStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FineResponse(
        Long id,
        Long borrowRecordId,
        Long borrowItemId,
        Long userId,
        BigDecimal amount,
        FineReason reason,
        FineStatus status,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
    public static FineResponse from(Fine fine) {
        return new FineResponse(
                fine.getId(),
                fine.getBorrowRecord().getId(),
                fine.getBorrowItemId(),
                fine.getUserId(),
                fine.getAmount(),
                fine.getReason(),
                fine.getStatus(),
                fine.getPaidAt(),
                fine.getCreatedAt()
        );
    }
}
