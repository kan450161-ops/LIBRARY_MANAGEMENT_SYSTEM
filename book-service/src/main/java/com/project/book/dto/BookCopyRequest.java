package com.project.book.dto;

import com.project.book.entity.CopyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookCopyRequest(
        @NotNull(message = "bookId không được để trống")
        Long bookId,

        @NotBlank(message = "Mã vạch (barcode) không được để trống")
        @Size(max = 100, message = "Mã vạch tối đa 100 ký tự")
        String barcode,

        CopyStatus status,

        @Size(max = 100, message = "Vị trí kệ tối đa 100 ký tự")
        String shelfLocation
) {
}
