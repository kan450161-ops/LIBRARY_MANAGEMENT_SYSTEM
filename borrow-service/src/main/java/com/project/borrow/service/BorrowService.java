package com.project.borrow.service;

import com.project.borrow.config.BusinessException;
import com.project.borrow.config.ResourceNotFoundException;
import com.project.borrow.dto.*;
import com.project.borrow.entity.*;
import com.project.borrow.repository.BorrowItemRepository;
import com.project.borrow.repository.BorrowRecordRepository;
import com.project.borrow.repository.FineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private static final int DEFAULT_BORROW_DAYS = 14;
    private static final BigDecimal OVERDUE_FINE_PER_DAY = new BigDecimal("5000");

    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowItemRepository borrowItemRepository;
    private final FineRepository fineRepository;

    @Transactional
    public BorrowRecordResponse createBorrow(BorrowCreateRequest request) {
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = request.dueDate() != null ? request.dueDate() : borrowDate.plusDays(DEFAULT_BORROW_DAYS);
        if (!dueDate.isAfter(borrowDate)) {
            throw new BusinessException("Ngày hẹn trả (dueDate) phải sau ngày mượn");
        }

        // Kiểm tra trùng bookCopyId trong cùng yêu cầu
        Set<Long> copyIds = new HashSet<>();
        for (BorrowItemRequest itemReq : request.items()) {
            if (!copyIds.add(itemReq.bookCopyId())) {
                throw new BusinessException("Trùng bookCopyId trong phiếu mượn: " + itemReq.bookCopyId());
            }
            if (borrowItemRepository.existsByBookCopyIdAndStatus(itemReq.bookCopyId(), BorrowItemStatus.BORROWED)) {
                throw new BusinessException("Bản sao sách ID " + itemReq.bookCopyId() + " hiện đang được mượn");
            }
        }

        BorrowRecord record = BorrowRecord.builder()
                .userId(request.userId())
                .handledBy(request.handledBy())
                .borrowDate(borrowDate)
                .dueDate(dueDate)
                .status(BorrowStatus.BORROWED)
                .note(request.note())
                .build();

        for (BorrowItemRequest itemReq : request.items()) {
            BorrowItem item = BorrowItem.builder()
                    .bookId(itemReq.bookId())
                    .bookCopyId(itemReq.bookCopyId())
                    .status(BorrowItemStatus.BORROWED)
                    .build();
            record.addItem(item);
        }

        BorrowRecord saved = borrowRecordRepository.save(record);
        return BorrowRecordResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public BorrowRecordResponse getById(Long id) {
        BorrowRecord record = findRecordOrThrow(id);
        return BorrowRecordResponse.from(record);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getAll() {
        return borrowRecordRepository.findAll().stream()
                .map(BorrowRecordResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getByUserId(Long userId) {
        return borrowRecordRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(BorrowRecordResponse::from)
                .toList();
    }

    @Transactional
    public BorrowRecordResponse returnBooks(Long borrowRecordId, ReturnBooksRequest request) {
        BorrowRecord record = findRecordOrThrow(borrowRecordId);
        if (record.getStatus() == BorrowStatus.RETURNED || record.getStatus() == BorrowStatus.CANCELLED) {
            throw new BusinessException("Phiếu mượn này đã hoàn tất hoặc đã hủy");
        }

        Map<Long, BorrowItem> itemMap = record.getItems().stream()
                .collect(Collectors.toMap(BorrowItem::getId, Function.identity()));

        LocalDate today = LocalDate.now();
        for (ReturnItemRequest req : request.items()) {
            BorrowItem item = itemMap.get(req.borrowItemId());
            if (item == null) {
                throw new ResourceNotFoundException("Không tìm thấy borrowItemId " + req.borrowItemId() + " trong phiếu mượn " + borrowRecordId);
            }
            if (item.getStatus() != BorrowItemStatus.BORROWED) {
                throw new BusinessException("Sách có borrowItemId " + req.borrowItemId() + " đã được xử lý trả trước đó");
            }
            if (req.status() == BorrowItemStatus.BORROWED) {
                throw new BusinessException("Trạng thái trả không hợp lệ: BORROWED");
            }

            item.setStatus(req.status());
            item.setReturnDate(today);
            item.setConditionNote(req.conditionNote());
        }

        boolean allProcessed = record.getItems().stream()
                .allMatch(i -> i.getStatus() != BorrowItemStatus.BORROWED);
        if (allProcessed) {
            record.setStatus(BorrowStatus.RETURNED);
            record.setReturnDate(today);
        }

        // Tính tiền phạt quá hạn nếu trả trễ
        if (today.isAfter(record.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
            BigDecimal fineAmount = OVERDUE_FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
            Fine overdueFine = Fine.builder()
                    .borrowRecord(record)
                    .userId(record.getUserId())
                    .amount(fineAmount)
                    .reason(FineReason.OVERDUE)
                    .status(FineStatus.UNPAID)
                    .build();
            fineRepository.save(overdueFine);
        }

        BorrowRecord saved = borrowRecordRepository.save(record);
        return BorrowRecordResponse.from(saved);
    }

    private BorrowRecord findRecordOrThrow(Long id) {
        return borrowRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn với ID: " + id));
    }
}
