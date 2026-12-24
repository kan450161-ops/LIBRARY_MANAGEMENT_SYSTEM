package com.project.borrow.service;

import com.project.borrow.config.BusinessException;
import com.project.borrow.config.ResourceNotFoundException;
import com.project.borrow.dto.FineCreateRequest;
import com.project.borrow.dto.FineResponse;
import com.project.borrow.entity.BorrowRecord;
import com.project.borrow.entity.Fine;
import com.project.borrow.entity.FineStatus;
import com.project.borrow.event.BorrowEventProducer;
import com.project.borrow.event.BorrowNotificationEvent;
import com.project.borrow.repository.BorrowRecordRepository;
import com.project.borrow.repository.FineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FineService {

    private final FineRepository fineRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowEventProducer borrowEventProducer;

    @Transactional
    public FineResponse createFine(FineCreateRequest request) {
        BorrowRecord record = borrowRecordRepository.findById(request.borrowRecordId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn ID: " + request.borrowRecordId()));

        Fine fine = Fine.builder()
                .borrowRecord(record)
                .borrowItemId(request.borrowItemId())
                .userId(record.getUserId())
                .amount(request.amount())
                .reason(request.reason())
                .status(FineStatus.UNPAID)
                .build();

        Fine saved = fineRepository.save(fine);

        borrowEventProducer.publishNotification(new BorrowNotificationEvent(
                saved.getUserId(),
                record.getId(),
                "FINE_CREATED",
                "Thông báo tiền phạt",
                "Phát sinh khoản phạt " + saved.getAmount() + " VNĐ (lý do: " + saved.getReason() + ")",
                LocalDateTime.now()
        ));

        return FineResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getByUserId(Long userId) {
        return fineRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(FineResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getByBorrowRecordId(Long borrowRecordId) {
        return fineRepository.findByBorrowRecordId(borrowRecordId).stream()
                .map(FineResponse::from)
                .toList();
    }

    @Transactional
    public FineResponse payFine(Long fineId) {
        Fine fine = findFineOrThrow(fineId);
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new BusinessException("Khoản phạt này không ở trạng thái UNPAID");
        }
        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        return FineResponse.from(fineRepository.save(fine));
    }

    @Transactional
    public FineResponse waiveFine(Long fineId) {
        Fine fine = findFineOrThrow(fineId);
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new BusinessException("Khoản phạt này không ở trạng thái UNPAID");
        }
        fine.setStatus(FineStatus.WAIVED);
        return FineResponse.from(fineRepository.save(fine));
    }

    private Fine findFineOrThrow(Long id) {
        return fineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoản phạt ID: " + id));
    }
}
