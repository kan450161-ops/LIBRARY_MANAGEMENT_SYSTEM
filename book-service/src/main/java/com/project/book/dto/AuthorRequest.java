package com.project.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequest(
        @NotBlank(message = "Tên tác giả không được để trống")
        @Size(max = 150, message = "Tên tác giả tối đa 150 ký tự")
        String name,

        String biography,

        @Size(max = 100, message = "Quốc tịch tối đa 100 ký tự")
        String nationality
) {
}
