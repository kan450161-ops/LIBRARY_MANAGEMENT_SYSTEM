package com.project.borrow.service;

import com.project.borrow.config.BusinessException;
import com.project.borrow.config.ResourceNotFoundException;
import com.project.borrow.dto.ReservationCreateRequest;
import com.project.borrow.dto.ReservationResponse;
import com.project.borrow.entity.Reservation;
import com.project.borrow.entity.ReservationStatus;
import com.project.borrow.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    @Transactional
    public ReservationResponse createReservation(ReservationCreateRequest request) {
        Reservation reservation = Reservation.builder()
                .userId(request.userId())
                .bookId(request.bookId())
                .note(request.note())
                .status(ReservationStatus.PENDING)
                .build();
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getByUserId(Long userId) {
        return reservationRepository.findByUserIdOrderByReservationDateDesc(userId).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional
    public ReservationResponse updateStatus(Long id, ReservationStatus newStatus) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu đặt trước ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED || reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Không thể thay đổi trạng thái yêu cầu đặt trước đã kết thúc");
        }
        reservation.setStatus(newStatus);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }
}
