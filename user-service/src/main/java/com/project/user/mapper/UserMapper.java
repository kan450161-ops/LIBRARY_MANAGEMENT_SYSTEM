package com.project.user.mapper;

import com.project.user.dto.UserRequest;
import com.project.user.dto.UserResponse;
import com.project.user.entity.User;
import com.project.user.enums.UserStatus;

public class UserMapper {

    // Convert incoming UserRequest into User Entity.
    public static User toEntity(UserRequest request) {
        return User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .phone(null)
                .address(null)
                .role(request.role())
                .status(request.status() != null
                        ? request.status()
                        : UserStatus.ACTIVE)
                .build();
    }

    // Convert User Entity into UserResponse.
    // Password is intentionally excluded from the response.
    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }

    // Update an existing User Entity from UserRequest.
    public static void updateEntity(User user, UserRequest request) {
        user.setFullName(request.fullName());
        user.setEmail(request.email());

        if (request.role() != null) {
            user.setRole(request.role());
        }

        if (request.status() != null) {
            user.setStatus(request.status());
        }
    }
}