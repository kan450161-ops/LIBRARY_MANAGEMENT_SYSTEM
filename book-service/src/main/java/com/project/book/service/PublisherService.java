package com.project.book.service;

import com.project.book.dto.PublisherRequest;
import com.project.book.dto.PublisherResponse;
import com.project.book.entity.Publisher;
import com.project.book.exception.BusinessException;
import com.project.book.exception.DuplicateResourceException;
import com.project.book.exception.ResourceNotFoundException;
import com.project.book.repository.BookRepository;
import com.project.book.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublisherService {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    public List<PublisherResponse> getAll() {
        return publisherRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(PublisherResponse::from)
                .toList();
    }

    public PublisherResponse getById(Long id) {
        return PublisherResponse.from(findEntityById(id));
    }

    @Transactional
    public PublisherResponse create(PublisherRequest request) {
        String name = request.name().trim();
        if (publisherRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Nhà xuất bản đã tồn tại: " + name);
        }

        Publisher publisher = Publisher.builder()
                .name(name)
                .address(request.address())
                .phone(request.phone())
                .email(request.email())
                .build();

        return PublisherResponse.from(publisherRepository.save(publisher));
    }

    @Transactional
    public PublisherResponse update(Long id, PublisherRequest request) {
        Publisher publisher = findEntityById(id);
        String name = request.name().trim();
        if (publisherRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Nhà xuất bản đã tồn tại: " + name);
        }

        publisher.setName(name);
        publisher.setAddress(request.address());
        publisher.setPhone(request.phone());
        publisher.setEmail(request.email());
        return PublisherResponse.from(publisherRepository.save(publisher));
    }

    @Transactional
    public void delete(Long id) {
        Publisher publisher = findEntityById(id);
        if (bookRepository.existsByPublisherId(id)) {
            throw new BusinessException("Không thể xóa nhà xuất bản đang có sách tham chiếu (id=" + id + ")");
        }
        publisherRepository.delete(publisher);
    }

    private Publisher findEntityById(Long id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà xuất bản với id=" + id));
    }
}
