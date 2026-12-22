package com.project.book.dto;

import com.project.book.entity.BookCopy;
import com.project.book.entity.CopyStatus;

import java.time.LocalDateTime;

public record BookCopyResponse(
        Long id,
        Long bookId,
        String bookTitle,
        String barcode,
        CopyStatus status,
        String shelfLocation,
        LocalDateTime createdAt
) {
    public static BookCopyResponse from(BookCopy copy) {
        return new BookCopyResponse(
                copy.getId(),
                copy.getBook().getId(),
                copy.getBook().getTitle(),
                copy.getBarcode(),
                copy.getStatus(),
                copy.getShelfLocation(),
                copy.getCreatedAt()
        );
    }
}
