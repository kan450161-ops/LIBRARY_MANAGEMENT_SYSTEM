package com.project.user.dto;

import com.project.user.enums.UserRole;
import com.project.user.enums.UserStatus;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String address,
        UserRole role,
        UserStatus status,
        LocalDateTime createdAt
) {
}
