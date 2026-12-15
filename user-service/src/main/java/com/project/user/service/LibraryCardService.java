package com.project.user.service;

import com.project.user.dto.LibraryCardRequest;
import com.project.user.dto.LibraryCardResponse;
import com.project.user.entity.LibraryCard;
import com.project.user.entity.User;
import com.project.user.exception.DuplicateResourceException;
import com.project.user.exception.ResourceNotFoundException;
import com.project.user.mapper.LibraryCardMapper;
import com.project.user.repository.LibraryCardRepository;
import com.project.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class LibraryCardService {

    private final LibraryCardRepository libraryCardRepository;
    private final UserRepository userRepository;

    public LibraryCardService(
            LibraryCardRepository libraryCardRepository,
            UserRepository userRepository) {

        this.libraryCardRepository = libraryCardRepository;
        this.userRepository = userRepository;
    }

    // CREATE: Validate user and card information before saving.
    public LibraryCardResponse createCard(LibraryCardRequest request) {

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy người dùng với ID: "
                                + request.userId()));

        if (libraryCardRepository.existsByUser_Id(request.userId())) {
            throw new DuplicateResourceException(
                    "Người dùng đã sở hữu thẻ thư viện");
        }

        if (libraryCardRepository.existsByCardNumber(request.cardNumber())) {
            throw new DuplicateResourceException(
                    "Số thẻ đã tồn tại: " + request.cardNumber());
        }

        validateDates(request.issuedDate(), request.expiryDate());

        LibraryCard card = LibraryCardMapper.toEntity(request, user);

        return LibraryCardMapper.toResponse(
                libraryCardRepository.save(card));
    }

    // READ: Retrieve all library cards.
    @Transactional(readOnly = true)
    public List<LibraryCardResponse> getAllCards() {

        return libraryCardRepository.findAll()
                .stream()
                .map(LibraryCardMapper::toResponse)
                .toList();
    }

    // READ: Retrieve a library card by its ID.
    @Transactional(readOnly = true)
    public LibraryCardResponse getCardById(Long id) {

        return LibraryCardMapper.toResponse(findCardById(id));
    }

    // Borrow Service will call this operation through OpenFeign.
    // It receives card information without accessing User Service's database.
    @Transactional(readOnly = true)
    public LibraryCardResponse getCardByUserId(Long userId) {

        LibraryCard card = libraryCardRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy thẻ của người dùng ID: " + userId));

        return LibraryCardMapper.toResponse(card);
    }

    // UPDATE: Modify card information without changing its owner.
    public LibraryCardResponse updateCard(
            Long id,
            LibraryCardRequest request) {

        LibraryCard card = findCardById(id);

        if (!card.getUser().getId().equals(request.userId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Không được thay đổi chủ sở hữu thẻ");
        }

        if (!card.getCardNumber().equals(request.cardNumber())
                && libraryCardRepository.existsByCardNumber(
                        request.cardNumber())) {

            throw new DuplicateResourceException(
                    "Số thẻ đã tồn tại: " + request.cardNumber());
        }

        validateDates(request.issuedDate(), request.expiryDate());

        LibraryCardMapper.updateEntity(card, request);

        return LibraryCardMapper.toResponse(
                libraryCardRepository.save(card));
    }

    // DELETE: Remove an existing library card.
    public void deleteCard(Long id) {

        LibraryCard card = findCardById(id);

        libraryCardRepository.delete(card);
    }

    private LibraryCard findCardById(Long id) {

        return libraryCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy thẻ thư viện với ID: " + id));
    }

    private void validateDates(
            LocalDate issuedDate,
            LocalDate expiryDate) {

        if (issuedDate.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ngày cấp không được nằm trong tương lai");
        }

        if (!expiryDate.isAfter(issuedDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ngày hết hạn phải sau ngày cấp");
        }

        if (!expiryDate.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ngày hết hạn phải ở tương lai");
        }
    }
}