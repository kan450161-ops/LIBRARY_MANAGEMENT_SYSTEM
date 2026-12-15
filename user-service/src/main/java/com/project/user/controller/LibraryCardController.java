package com.project.user.controller;

import com.project.user.dto.LibraryCardRequest;
import com.project.user.dto.LibraryCardResponse;
import com.project.user.service.LibraryCardService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/library-cards")
public class LibraryCardController {

    private final LibraryCardService libraryCardService;

    public LibraryCardController(
            LibraryCardService libraryCardService) {

        this.libraryCardService = libraryCardService;
    }

    // CREATE: Validate request and create a library card.
    @PostMapping
    public ResponseEntity<LibraryCardResponse> createCard(
            @Valid @RequestBody LibraryCardRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(libraryCardService.createCard(request));
    }

    // READ: Retrieve all library cards.
    @GetMapping
    public ResponseEntity<List<LibraryCardResponse>> getAllCards() {

        return ResponseEntity.ok(
                libraryCardService.getAllCards());
    }

    // READ: Retrieve a library card by its ID.
    @GetMapping("/{id}")
    public ResponseEntity<LibraryCardResponse> getCardById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                libraryCardService.getCardById(id));
    }

    // Internal service communication:
    // Borrow Service calls this endpoint through OpenFeign
    // to retrieve the user's library card information.
    @GetMapping("/user/{userId}")
    public ResponseEntity<LibraryCardResponse> getCardByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                libraryCardService.getCardByUserId(userId));
    }

    // UPDATE: Update an existing library card.
    @PutMapping("/{id}")
    public ResponseEntity<LibraryCardResponse> updateCard(
            @PathVariable Long id,
            @Valid @RequestBody LibraryCardRequest request) {

        return ResponseEntity.ok(
                libraryCardService.updateCard(id, request));
    }

    // DELETE: Remove an existing library card.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long id) {

        libraryCardService.deleteCard(id);

        return ResponseEntity.noContent().build();
    }
}