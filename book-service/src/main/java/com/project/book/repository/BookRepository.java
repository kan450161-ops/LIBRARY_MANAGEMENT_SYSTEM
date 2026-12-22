package com.project.book.repository;

import com.project.book.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbnIgnoreCase(String isbn);

    boolean existsByIsbnIgnoreCaseAndIdNot(String isbn, Long id);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByPublisherId(Long publisherId);

    boolean existsByAuthorsId(Long authorId);

    @EntityGraph(attributePaths = {"category", "publisher", "authors"})
    List<Book> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"category", "publisher", "authors"})
    Optional<Book> findWithDetailsById(Long id);
}
