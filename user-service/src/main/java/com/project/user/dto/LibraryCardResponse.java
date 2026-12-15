package com.project.user.dto;

import com.project.user.enums.CardStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LibraryCardResponse(
        Long id,
        Long userId,
        String customerName,
        String cardNumber,
        LocalDate issuedDate,
        LocalDate expiryDate,
        CardStatus status,
        LocalDateTime createdAt
) {
}
