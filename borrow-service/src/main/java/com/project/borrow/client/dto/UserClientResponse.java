package com.project.borrow.client.dto;

import java.time.LocalDateTime;

public record UserClientResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String address,
        String role,
        String status,
        LocalDateTime createdAt
) {
}
