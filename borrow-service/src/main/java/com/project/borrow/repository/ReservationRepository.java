package com.project.borrow.repository;

import com.project.borrow.entity.Reservation;
import com.project.borrow.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByReservationDateDesc(Long userId);

    List<Reservation> findByBookIdAndStatus(Long bookId, ReservationStatus status);
}
