package com.project.borrow.client.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LibraryCardClientResponse(
        Long id,
        Long userId,
        String customerName,
        String cardNumber,
        LocalDate issuedDate,
        LocalDate expiryDate,
        String status,
        LocalDateTime createdAt
) {
}
