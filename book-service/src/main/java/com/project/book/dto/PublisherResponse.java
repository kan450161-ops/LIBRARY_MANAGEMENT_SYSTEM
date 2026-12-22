package com.project.book.dto;

import com.project.book.entity.Publisher;

import java.time.LocalDateTime;

public record PublisherResponse(
        Long id,
        String name,
        String address,
        String phone,
        String email,
        LocalDateTime createdAt
) {
    public static PublisherResponse from(Publisher publisher) {
        return new PublisherResponse(
                publisher.getId(),
                publisher.getName(),
                publisher.getAddress(),
                publisher.getPhone(),
                publisher.getEmail(),
                publisher.getCreatedAt()
        );
    }
}
