package com.project.book.dto;

import com.project.book.entity.Author;

import java.time.LocalDateTime;

public record AuthorResponse(
        Long id,
        String name,
        String biography,
        String nationality,
        LocalDateTime createdAt
) {
    public static AuthorResponse from(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getName(),
                author.getBiography(),
                author.getNationality(),
                author.getCreatedAt()
        );
    }
}
