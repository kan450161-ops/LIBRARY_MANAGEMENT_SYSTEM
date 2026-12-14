package com.project.borrow.repository;

import com.project.borrow.entity.BorrowRecord;
import com.project.borrow.entity.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<BorrowRecord> findByStatus(BorrowStatus status);

    List<BorrowRecord> findByStatusAndDueDateBefore(BorrowStatus status, LocalDate date);
}
