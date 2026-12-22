package com.project.book.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public record BookRequest(
        @NotBlank(message = "ISBN không được để trống")
        @Size(max = 30, message = "ISBN tối đa 30 ký tự")
        String isbn,

        @NotBlank(message = "Tiêu đề sách không được để trống")
        @Size(max = 255, message = "Tiêu đề sách tối đa 255 ký tự")
        String title,

        String description,

        @Min(value = 1000, message = "Năm xuất bản không hợp lệ")
        @Max(value = 2100, message = "Năm xuất bản không hợp lệ")
        Integer publishedYear,

        @Size(max = 50, message = "Ngôn ngữ tối đa 50 ký tự")
        String language,

        @Min(value = 1, message = "Số trang phải lớn hơn 0")
        Integer pageCount,

        @NotNull(message = "categoryId không được để trống")
        Long categoryId,

        @NotNull(message = "publisherId không được để trống")
        Long publisherId,

        @NotEmpty(message = "Sách phải có ít nhất 1 tác giả (authorIds)")
        List<Long> authorIds
) {
}
