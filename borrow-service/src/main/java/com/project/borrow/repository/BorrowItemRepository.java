package com.project.borrow.repository;

import com.project.borrow.entity.BorrowItem;
import com.project.borrow.entity.BorrowItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowItemRepository extends JpaRepository<BorrowItem, Long> {

    List<BorrowItem> findByBorrowRecordId(Long borrowRecordId);

    boolean existsByBookCopyIdAndStatus(Long bookCopyId, BorrowItemStatus status);
}
