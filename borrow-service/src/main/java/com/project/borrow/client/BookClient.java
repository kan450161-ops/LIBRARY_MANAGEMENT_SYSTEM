package com.project.borrow.client;

import com.project.borrow.client.dto.BookClientResponse;
import com.project.borrow.client.dto.BookCopyClientResponse;
import com.project.borrow.client.dto.BookCopyUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "book-service", url = "${services.book.url}")
public interface BookClient {

    @GetMapping("/api/books/{id}")
    BookClientResponse getBookById(@PathVariable("id") Long id);

    @GetMapping("/api/copies/{id}")
    BookCopyClientResponse getBookCopyById(@PathVariable("id") Long id);

    @PutMapping("/api/copies/{id}")
    BookCopyClientResponse updateCopy(
            @PathVariable("id") Long id,
            @RequestBody BookCopyUpdateRequest request
    );
}
