package com.project.user.mapper;

import com.project.user.dto.LibraryCardRequest;
import com.project.user.dto.LibraryCardResponse;
import com.project.user.entity.LibraryCard;
import com.project.user.entity.User;
import com.project.user.enums.CardStatus;

public class LibraryCardMapper {

    public static LibraryCard toEntity(
            LibraryCardRequest request,
            User user) {

        return LibraryCard.builder()
                .user(user)
                .cardNumber(request.cardNumber())
                .issuedDate(request.issuedDate())
                .expiryDate(request.expiryDate())
                .status(CardStatus.ACTIVE)
                .build();
    }

    public static LibraryCardResponse toResponse(LibraryCard card) {
        return new LibraryCardResponse(
                card.getId(),
                card.getUser().getId(),
                card.getUser().getFullName(),
                card.getCardNumber(),
                card.getIssuedDate(),
                card.getExpiryDate(),
                card.getStatus(),
                card.getCreatedAt()
        );
    }

    public static void updateEntity(
            LibraryCard card,
            LibraryCardRequest request) {

        card.setCardNumber(request.cardNumber());
        card.setIssuedDate(request.issuedDate());
        card.setExpiryDate(request.expiryDate());
    }
}