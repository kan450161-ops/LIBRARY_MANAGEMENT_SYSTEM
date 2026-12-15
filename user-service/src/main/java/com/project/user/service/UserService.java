package com.project.user.service;

import com.project.user.dto.UserRequest;
import com.project.user.dto.UserResponse;
import com.project.user.dto.UserUpdateRequest;
import com.project.user.entity.User;
import com.project.user.exception.DuplicateResourceException;
import com.project.user.exception.ResourceNotFoundException;
import com.project.user.mapper.UserMapper;
import com.project.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a new user and encrypt password before saving.
    public UserResponse createUser(UserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    "Email đã được sử dụng: " + request.email()
            );
        }

        User user = UserMapper.toEntity(request);

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        User savedUser = userRepository.save(user);

        return UserMapper.toResponse(savedUser);
    }

    // Retrieve all users.
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    // Retrieve a user by ID.
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = findUserById(id);

        return UserMapper.toResponse(user);
    }

    // Update user profile without changing password, role or status.
    public UserResponse updateUser(
            Long id,
            UserUpdateRequest request) {

        User user = findUserById(id);

        userRepository.findByEmail(request.email())
                .filter(existingUser ->
                        !existingUser.getId().equals(id))
                .ifPresent(existingUser -> {
                    throw new DuplicateResourceException(
                            "Email đã được sử dụng: " + request.email()
                    );
                });

        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setAddress(request.address());

        User updatedUser = userRepository.save(user);

        return UserMapper.toResponse(updatedUser);
    }

    // Delete a user by ID.
    public void deleteUser(Long id) {

        User user = findUserById(id);

        userRepository.delete(user);
    }

    // Find user or throw 404 exception.
    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy người dùng với ID: " + id
                        )
                );
    }
}