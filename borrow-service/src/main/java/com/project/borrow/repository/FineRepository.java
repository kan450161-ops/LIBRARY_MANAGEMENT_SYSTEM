package com.project.borrow.repository;

import com.project.borrow.entity.Fine;
import com.project.borrow.entity.FineStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Fine> findByBorrowRecordId(Long borrowRecordId);

    boolean existsByUserIdAndStatus(Long userId, FineStatus status);
}
