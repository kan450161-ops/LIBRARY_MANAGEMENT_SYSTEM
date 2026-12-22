package com.project.book.service;

import com.project.book.dto.AuthorRequest;
import com.project.book.dto.AuthorResponse;
import com.project.book.entity.Author;
import com.project.book.exception.BusinessException;
import com.project.book.exception.DuplicateResourceException;
import com.project.book.exception.ResourceNotFoundException;
import com.project.book.repository.AuthorRepository;
import com.project.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public List<AuthorResponse> getAll() {
        return authorRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(AuthorResponse::from)
                .toList();
    }

    public AuthorResponse getById(Long id) {
        return AuthorResponse.from(findEntityById(id));
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        String name = request.name().trim();
        if (authorRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Tác giả đã tồn tại: " + name);
        }

        Author author = Author.builder()
                .name(name)
                .biography(request.biography())
                .nationality(request.nationality())
                .build();

        return AuthorResponse.from(authorRepository.save(author));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = findEntityById(id);
        String name = request.name().trim();
        if (authorRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Tác giả đã tồn tại: " + name);
        }

        author.setName(name);
        author.setBiography(request.biography());
        author.setNationality(request.nationality());
        return AuthorResponse.from(authorRepository.save(author));
    }

    @Transactional
    public void delete(Long id) {
        Author author = findEntityById(id);
        if (bookRepository.existsByAuthorsId(id)) {
            throw new BusinessException("Không thể xóa tác giả đang được gán cho sách (id=" + id + ")");
        }
        authorRepository.delete(author);
    }

    private Author findEntityById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tác giả với id=" + id));
    }
}
