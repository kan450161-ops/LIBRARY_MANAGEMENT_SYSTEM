package com.project.book.service;

import com.project.book.dto.BookRequest;
import com.project.book.dto.BookResponse;
import com.project.book.entity.Author;
import com.project.book.entity.Book;
import com.project.book.entity.Category;
import com.project.book.entity.Publisher;
import com.project.book.exception.BusinessException;
import com.project.book.exception.DuplicateResourceException;
import com.project.book.exception.ResourceNotFoundException;
import com.project.book.repository.AuthorRepository;
import com.project.book.repository.BookCopyRepository;
import com.project.book.repository.BookRepository;
import com.project.book.repository.CategoryRepository;
import com.project.book.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final AuthorRepository authorRepository;
    private final BookCopyRepository bookCopyRepository;

    public List<BookResponse> getAll() {
        return bookRepository.findAllByOrderByIdAsc()
                .stream()
                .map(BookResponse::from)
                .toList();
    }

    public BookResponse getById(Long id) {
        Book book = bookRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + id));
        return BookResponse.from(book);
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbnIgnoreCase(isbn)) {
            throw new DuplicateResourceException("ISBN đã tồn tại: " + isbn);
        }

        Category category = findCategory(request.categoryId());
        Publisher publisher = findPublisher(request.publisherId());
        Set<Author> authors = resolveAuthors(request.authorIds());

        Book book = Book.builder()
                .isbn(isbn)
                .title(request.title().trim())
                .description(request.description())
                .publishedYear(request.publishedYear())
                .language(request.language())
                .pageCount(request.pageCount())
                .category(category)
                .publisher(publisher)
                .authors(authors)
                .build();

        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = bookRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + id));

        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbnIgnoreCaseAndIdNot(isbn, id)) {
            throw new DuplicateResourceException("ISBN đã tồn tại: " + isbn);
        }

        Category category = findCategory(request.categoryId());
        Publisher publisher = findPublisher(request.publisherId());
        Set<Author> authors = resolveAuthors(request.authorIds());

        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setDescription(request.description());
        book.setPublishedYear(request.publishedYear());
        book.setLanguage(request.language());
        book.setPageCount(request.pageCount());
        book.setCategory(category);
        book.setPublisher(publisher);
        book.getAuthors().clear();
        book.getAuthors().addAll(authors);

        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse addAuthor(Long bookId, Long authorId) {
        Book book = bookRepository.findWithDetailsById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + bookId));
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tác giả với id=" + authorId));

        boolean alreadyLinked = book.getAuthors().stream().anyMatch(a -> a.getId().equals(authorId));
        if (alreadyLinked) {
            throw new DuplicateResourceException("Tác giả id=" + authorId + " đã được gán cho sách id=" + bookId);
        }

        book.getAuthors().add(author);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse removeAuthor(Long bookId, Long authorId) {
        Book book = bookRepository.findWithDetailsById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + bookId));

        boolean removed = book.getAuthors().removeIf(a -> a.getId().equals(authorId));
        if (!removed) {
            throw new ResourceNotFoundException("Tác giả id=" + authorId + " không thuộc sách id=" + bookId);
        }
        if (book.getAuthors().isEmpty()) {
            throw new BusinessException("Sách phải có ít nhất 1 tác giả");
        }

        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id=" + id));
        if (bookCopyRepository.existsByBookId(id)) {
            throw new BusinessException("Không thể xóa sách đang có bản sao (book_copies) tham chiếu (id=" + id + ")");
        }
        bookRepository.delete(book);
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thể loại với id=" + categoryId));
    }

    private Publisher findPublisher(Long publisherId) {
        return publisherRepository.findById(publisherId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà xuất bản với id=" + publisherId));
    }

    private Set<Author> resolveAuthors(List<Long> authorIds) {
        Set<Long> uniqueIds = new LinkedHashSet<>(authorIds);
        Map<Long, Author> foundMap = authorRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Author::getId, Function.identity()));

        Set<Author> result = new LinkedHashSet<>();
        for (Long authorId : uniqueIds) {
            Author author = foundMap.get(authorId);
            if (author == null) {
                throw new ResourceNotFoundException("Không tìm thấy tác giả với id=" + authorId);
            }
            result.add(author);
        }
        return result;
    }
}
