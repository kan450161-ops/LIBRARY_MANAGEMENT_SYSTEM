package com.project.borrow.controller;

import com.project.borrow.dto.FineCreateRequest;
import com.project.borrow.dto.FineResponse;
import com.project.borrow.service.FineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fines")
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;

    @PostMapping
    public ResponseEntity<FineResponse> createFine(@Valid @RequestBody FineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fineService.createFine(request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FineResponse>> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(fineService.getByUserId(userId));
    }

    @GetMapping("/borrow/{borrowRecordId}")
    public ResponseEntity<List<FineResponse>> getByBorrowRecordId(@PathVariable Long borrowRecordId) {
        return ResponseEntity.ok(fineService.getByBorrowRecordId(borrowRecordId));
    }

    @PatchMapping("/{id}/pay")
    public ResponseEntity<FineResponse> payFine(@PathVariable Long id) {
        return ResponseEntity.ok(fineService.payFine(id));
    }

    @PatchMapping("/{id}/waive")
    public ResponseEntity<FineResponse> waiveFine(@PathVariable Long id) {
        return ResponseEntity.ok(fineService.waiveFine(id));
    }
}
