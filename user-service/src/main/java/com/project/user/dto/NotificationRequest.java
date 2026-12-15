package com.project.user.dto;

import com.project.user.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(

        @NotNull(message = "ID người dùng không được để trống")
        Long userId,

        @NotBlank(message = "Tiêu đề không được để trống")
        @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
        String title,

        @NotBlank(message = "Nội dung không được để trống")
        String message,

        @NotNull(message = "Loại thông báo không được để trống")
        NotificationType type
) {
}
