package com.project.borrow.controller;

import com.project.borrow.dto.BorrowCreateRequest;
import com.project.borrow.dto.BorrowRecordResponse;
import com.project.borrow.dto.ReturnBooksRequest;
import com.project.borrow.service.BorrowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    public ResponseEntity<BorrowRecordResponse> createBorrow(@Valid @RequestBody BorrowCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowService.createBorrow(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowRecordResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(borrowService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<BorrowRecordResponse>> getAll() {
        return ResponseEntity.ok(borrowService.getAll());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowRecordResponse>> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowService.getByUserId(userId));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowRecordResponse> returnBooks(
            @PathVariable Long id,
            @Valid @RequestBody ReturnBooksRequest request) {
        return ResponseEntity.ok(borrowService.returnBooks(id, request));
    }
}
