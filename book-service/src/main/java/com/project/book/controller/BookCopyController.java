package com.project.book.controller;

import com.project.book.dto.BookCopyRequest;
import com.project.book.dto.BookCopyResponse;
import com.project.book.service.BookCopyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/copies")
@RequiredArgsConstructor
public class BookCopyController {

    private final BookCopyService bookCopyService;

    @GetMapping
    public ResponseEntity<List<BookCopyResponse>> getAll(
            @RequestParam(required = false) Long bookId
    ) {
        return ResponseEntity.ok(bookCopyService.getAll(bookId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookCopyResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookCopyService.getById(id));
    }

    @PostMapping
    public ResponseEntity<BookCopyResponse> create(@Valid @RequestBody BookCopyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookCopyService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookCopyResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BookCopyRequest request
    ) {
        return ResponseEntity.ok(bookCopyService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookCopyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
