package com.project.book.service;

import com.project.book.dto.BookCopyRequest;
import com.project.book.dto.BookCopyResponse;
import com.project.book.entity.Book;
import com.project.book.entity.BookCopy;
import com.project.book.entity.CopyStatus;
import com.project.book.exception.DuplicateResourceException;
import com.project.book.exception.ResourceNotFoundException;
import com.project.book.repository.BookCopyRepository;
import com.project.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookCopyService {

    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;

    public List<BookCopyResponse> getAll(Long bookId) {
        List<BookCopy> copies;
        if (bookId != null) {
            if (!bookRepository.existsById(bookId)) {
                throw new ResourceNotFoundException("Không tìm thấy sách với id=" + bookId);
            }
            copies = bookCopyRepository.findByBookIdOrderByIdAsc(bookId);
        } else {
            copies = bookCopyRepository.findAllByOrderByIdAsc();
        }

        return copies.stream()
                .map(BookCopyResponse::from)
                .toList();
    }

    public BookCopyResponse getById(Long id) {
        BookCopy copy = bookCopyRepository.findWithBookById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản sao sách với id=" + id));
        return BookCopyResponse.from(copy);
    }

    @Transactional
    public BookCopyResponse create(BookCopyRequest request) {
        String barcode = request.barcode().trim();
        if (bookCopyRepository.existsByBarcodeIgnoreCase(barcode)) {
            throw new DuplicateResourceException("Mã vạch (barcode) đã tồn tại: " + barcode);
        }

        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + request.bookId()));

        BookCopy copy = BookCopy.builder()
                .book(book)
                .barcode(barcode)
                .status(request.status() != null ? request.status() : CopyStatus.AVAILABLE)
                .shelfLocation(request.shelfLocation())
                .build();

        return BookCopyResponse.from(bookCopyRepository.save(copy));
    }

    @Transactional
    public BookCopyResponse update(Long id, BookCopyRequest request) {
        BookCopy copy = bookCopyRepository.findWithBookById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản sao sách với id=" + id));

        String barcode = request.barcode().trim();
        if (bookCopyRepository.existsByBarcodeIgnoreCaseAndIdNot(barcode, id)) {
            throw new DuplicateResourceException("Mã vạch (barcode) đã tồn tại: " + barcode);
        }

        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + request.bookId()));

        copy.setBook(book);
        copy.setBarcode(barcode);
        if (request.status() != null) {
            copy.setStatus(request.status());
        }
        copy.setShelfLocation(request.shelfLocation());

        return BookCopyResponse.from(bookCopyRepository.save(copy));
    }

    @Transactional
    public void delete(Long id) {
        BookCopy copy = bookCopyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản sao sách với id=" + id));
        bookCopyRepository.delete(copy);
    }
}
