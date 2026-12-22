package com.project.borrow.client;

import com.project.borrow.client.dto.LibraryCardClientResponse;
import com.project.borrow.client.dto.UserClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${services.user.url}")
public interface UserClient {

    @GetMapping("/api/users/{id}")
    UserClientResponse getUserById(@PathVariable("id") Long id);

    @GetMapping("/api/library-cards/user/{userId}")
    LibraryCardClientResponse getCardByUserId(@PathVariable("userId") Long userId);
}
