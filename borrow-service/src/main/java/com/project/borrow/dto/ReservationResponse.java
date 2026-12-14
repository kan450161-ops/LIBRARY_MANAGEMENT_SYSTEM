package com.project.borrow.dto;

import com.project.borrow.entity.Reservation;
import com.project.borrow.entity.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long userId,
        Long bookId,
        LocalDateTime reservationDate,
        LocalDateTime expiryDate,
        ReservationStatus status,
        String note
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getUserId(),
                reservation.getBookId(),
                reservation.getReservationDate(),
                reservation.getExpiryDate(),
                reservation.getStatus(),
                reservation.getNote()
        );
    }
}
