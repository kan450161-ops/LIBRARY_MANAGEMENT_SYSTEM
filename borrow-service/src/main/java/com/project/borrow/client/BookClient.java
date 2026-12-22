package com.project.borrow.client;

import com.project.borrow.client.dto.BookClientResponse;
import com.project.borrow.client.dto.BookCopyClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "book-service", url = "${services.book.url}")
public interface BookClient {

    @GetMapping("/api/books/{id}")
    BookClientResponse getBookById(@PathVariable("id") Long id);

    @GetMapping("/api/book-copies/{id}")
    BookCopyClientResponse getBookCopyById(@PathVariable("id") Long id);

    @PatchMapping("/api/book-copies/{id}/status")
    BookCopyClientResponse updateCopyStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status
    );
}
