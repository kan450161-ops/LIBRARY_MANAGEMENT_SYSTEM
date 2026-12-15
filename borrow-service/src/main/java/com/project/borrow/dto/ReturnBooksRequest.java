package com.project.borrow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ReturnBooksRequest(
        @NotEmpty(message = "Danh sách sách trả không được rỗng")
        @Valid
        List<ReturnItemRequest> items
) {
}
