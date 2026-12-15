package com.project.user.repository;

import com.project.user.entity.LibraryCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibraryCardRepository extends JpaRepository<LibraryCard, Long> {

    Optional<LibraryCard> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    boolean existsByCardNumber(String cardNumber);
}
