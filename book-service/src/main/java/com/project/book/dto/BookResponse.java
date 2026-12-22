package com.project.book.dto;

import com.project.book.entity.Book;

import java.time.LocalDateTime;
import java.util.List;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String description,
        Integer publishedYear,
        String language,
        Integer pageCount,
        Long categoryId,
        String categoryName,
        Long publisherId,
        String publisherName,
        List<AuthorSummary> authors,
        LocalDateTime createdAt
) {
    public record AuthorSummary(Long id, String name) {
    }

    public static BookResponse from(Book book) {
        List<AuthorSummary> authorSummaries = book.getAuthors().stream()
                .map(author -> new AuthorSummary(author.getId(), author.getName()))
                .toList();

        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getDescription(),
                book.getPublishedYear(),
                book.getLanguage(),
                book.getPageCount(),
                book.getCategory().getId(),
                book.getCategory().getName(),
                book.getPublisher().getId(),
                book.getPublisher().getName(),
                authorSummaries,
                book.getCreatedAt()
        );
    }
}
