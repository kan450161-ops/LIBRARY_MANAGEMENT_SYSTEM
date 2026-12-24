package com.project.borrow.service;

import com.project.borrow.client.BookClient;
import com.project.borrow.client.UserClient;
import com.project.borrow.client.dto.BookCopyClientResponse;
import com.project.borrow.client.dto.BookCopyUpdateRequest;
import com.project.borrow.client.dto.LibraryCardClientResponse;
import com.project.borrow.client.dto.UserClientResponse;
import com.project.borrow.config.BusinessException;
import com.project.borrow.config.ResourceNotFoundException;
import com.project.borrow.dto.*;
import com.project.borrow.entity.*;
import com.project.borrow.event.BorrowEventProducer;
import com.project.borrow.event.BorrowNotificationEvent;
import com.project.borrow.repository.BorrowItemRepository;
import com.project.borrow.repository.BorrowRecordRepository;
import com.project.borrow.repository.FineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
    private final UserClient userClient;
    private final BookClient bookClient;
    private final BorrowEventProducer borrowEventProducer;

    @Transactional
    public BorrowRecordResponse createBorrow(BorrowCreateRequest request) {
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = request.dueDate() != null ? request.dueDate() : borrowDate.plusDays(DEFAULT_BORROW_DAYS);
        if (!dueDate.isAfter(borrowDate)) {
            throw new BusinessException("Ngày hẹn trả (dueDate) phải sau ngày mượn");
        }

        // 1. Xác minh độc giả và thẻ thư viện qua User Service (OpenFeign)
        verifyBorrowerEligibility(request.userId(), borrowDate);

        // 2. Xác minh từng bản sao sách qua Book Service (OpenFeign) & dữ liệu nội bộ
        Set<Long> copyIds = new HashSet<>();
        List<BookCopyClientResponse> verifiedCopies = new java.util.ArrayList<>();
        for (BorrowItemRequest itemReq : request.items()) {
            if (!copyIds.add(itemReq.bookCopyId())) {
                throw new BusinessException("Trùng bookCopyId trong phiếu mượn: " + itemReq.bookCopyId());
            }
            if (borrowItemRepository.existsByBookCopyIdAndStatus(itemReq.bookCopyId(), BorrowItemStatus.BORROWED)) {
                throw new BusinessException("Bản sao sách ID " + itemReq.bookCopyId() + " hiện đang được mượn");
            }
            verifiedCopies.add(verifyBookCopyAvailable(itemReq));
        }

        // 3. Lưu phiếu mượn vào DB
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

        // 4. Cập nhật trạng thái bản sao sách sang BORROWED ở Book Service
        for (BookCopyClientResponse copy : verifiedCopies) {
            updateBookCopyStatus(copy, "BORROWED");
        }

        // 5. Gửi sự kiện bất đồng bộ sang RabbitMQ (LAB 3)
        borrowEventProducer.publishNotification(new BorrowNotificationEvent(
                saved.getUserId(),
                saved.getId(),
                "BORROW_CREATED",
                "Mượn sách thành công",
                "Phiếu mượn #" + saved.getId() + " gồm " + saved.getItems().size() + " cuốn sách, hạn trả: " + saved.getDueDate(),
                LocalDateTime.now()
        ));

        return BorrowRecordResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public BorrowRecordResponse getById(Long id) {
        return BorrowRecordResponse.from(findRecordOrThrow(id));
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

            // Đồng bộ trạng thái bản sao sách về Book Service
            String targetCopyStatus = req.status() == BorrowItemStatus.RETURNED ? "AVAILABLE" : req.status().name();
            BookCopyClientResponse copy = bookClient.getBookCopyById(item.getBookCopyId());
            updateBookCopyStatus(copy, targetCopyStatus);
        }

        boolean allProcessed = record.getItems().stream()
                .allMatch(i -> i.getStatus() != BorrowItemStatus.BORROWED);
        if (allProcessed) {
            record.setStatus(BorrowStatus.RETURNED);
            record.setReturnDate(today);
        }

        // Tính tiền phạt quá hạn nếu trả trễ
        Fine savedOverdueFine = null;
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
            savedOverdueFine = fineRepository.save(overdueFine);
        }

        BorrowRecord saved = borrowRecordRepository.save(record);

        // Gửi sự kiện bất đồng bộ trả sách sang RabbitMQ (LAB 3)
        borrowEventProducer.publishNotification(new BorrowNotificationEvent(
                saved.getUserId(),
                saved.getId(),
                "BOOK_RETURNED",
                "Trả sách thành công",
                "Đã xử lý trả " + request.items().size() + " cuốn sách thuộc phiếu mượn #" + saved.getId(),
                LocalDateTime.now()
        ));

        if (savedOverdueFine != null) {
            borrowEventProducer.publishNotification(new BorrowNotificationEvent(
                    saved.getUserId(),
                    saved.getId(),
                    "FINE_CREATED",
                    "Phát sinh tiền phạt quá hạn",
                    "Phiếu mượn #" + saved.getId() + " trả quá hạn, số tiền phạt: " + savedOverdueFine.getAmount() + " VNĐ",
                    LocalDateTime.now()
            ));
        }

        return BorrowRecordResponse.from(saved);
    }

    private void verifyBorrowerEligibility(Long userId, LocalDate borrowDate) {
        UserClientResponse user = userClient.getUserById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("Không tìm thấy độc giả ID: " + userId);
        }
        if (!"ACTIVE".equalsIgnoreCase(user.status())) {
            throw new BusinessException("Tài khoản độc giả ID " + userId + " hiện không hoạt động (status=" + user.status() + ")");
        }

        LibraryCardClientResponse card = userClient.getCardByUserId(userId);
        if (card == null) {
            throw new BusinessException("Độc giả ID " + userId + " chưa có thẻ thư viện");
        }
        if (!"ACTIVE".equalsIgnoreCase(card.status())) {
            throw new BusinessException("Thẻ thư viện không hợp lệ hoặc đang bị khóa (status=" + card.status() + ")");
        }
        if (card.expiryDate() != null && card.expiryDate().isBefore(borrowDate)) {
            throw new BusinessException("Thẻ thư viện đã hết hạn vào ngày " + card.expiryDate());
        }

        if (fineRepository.existsByUserIdAndStatus(userId, FineStatus.UNPAID)) {
            throw new BusinessException("Độc giả ID " + userId + " còn khoản phạt chưa thanh toán, không thể mượn thêm sách");
        }
    }

    private BookCopyClientResponse verifyBookCopyAvailable(BorrowItemRequest itemReq) {
        BookCopyClientResponse copy = bookClient.getBookCopyById(itemReq.bookCopyId());
        if (copy == null) {
            throw new ResourceNotFoundException("Không tìm thấy bản sao sách ID: " + itemReq.bookCopyId());
        }
        if (copy.bookId() != null && !copy.bookId().equals(itemReq.bookId())) {
            throw new BusinessException("Bản sao ID " + itemReq.bookCopyId() + " không thuộc đầu sách ID " + itemReq.bookId());
        }
        if (!"AVAILABLE".equalsIgnoreCase(copy.status())) {
            throw new BusinessException("Bản sao sách ID " + itemReq.bookCopyId() + " không sẵn sàng để mượn (status=" + copy.status() + ")");
        }
        return copy;
    }

    private void updateBookCopyStatus(BookCopyClientResponse copy, String newStatus) {
        bookClient.updateCopy(
                copy.id(),
                new BookCopyUpdateRequest(copy.bookId(), copy.barcode(), newStatus, copy.shelfLocation())
        );
    }

    private BorrowRecord findRecordOrThrow(Long id) {
        return borrowRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn với ID: " + id));
    }
}
