package com.project.book.repository;

import com.project.book.entity.BookCopy;
import com.project.book.entity.CopyStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    boolean existsByBarcodeIgnoreCase(String barcode);

    boolean existsByBarcodeIgnoreCaseAndIdNot(String barcode, Long id);

    boolean existsByBookId(Long bookId);

    long countByBookId(Long bookId);

    long countByBookIdAndStatus(Long bookId, CopyStatus status);

    @EntityGraph(attributePaths = {"book"})
    List<BookCopy> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"book"})
    List<BookCopy> findByBookIdOrderByIdAsc(Long bookId);

    @EntityGraph(attributePaths = {"book"})
    Optional<BookCopy> findWithBookById(Long id);
}
