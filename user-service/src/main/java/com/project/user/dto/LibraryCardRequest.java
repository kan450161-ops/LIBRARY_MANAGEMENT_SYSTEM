package com.project.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LibraryCardRequest(

        @NotNull(message = "ID người dùng không được để trống")
        Long userId,

        @NotBlank(message = "Số thẻ không được để trống")
        @Size(max = 30, message = "Số thẻ không được vượt quá 30 ký tự")
        String cardNumber,

        @NotNull(message = "Ngày cấp không được để trống")
        LocalDate issuedDate,

        @NotNull(message = "Ngày hết hạn không được để trống")
        @Future(message = "Ngày hết hạn phải ở tương lai")
        LocalDate expiryDate
) {
}
