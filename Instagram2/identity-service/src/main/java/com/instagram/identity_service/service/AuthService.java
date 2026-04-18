package com.instagram.identity_service.service;

import com.instagram.identity_service.dto.AuthResponse;
import com.instagram.identity_service.dto.LoginRequest;
import com.instagram.identity_service.dto.RegisterRequest;
import com.instagram.identity_service.entity.UserAuth;
import com.instagram.identity_service.repository.UserAuthRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserAuthRepository repository;

    public AuthService(UserAuthRepository repository) {
        this.repository = repository;
    }

    public AuthResponse register(RegisterRequest request) {
        if (repository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        if (repository.findByUsername(request.username()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        UserAuth user = new UserAuth();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password());

        UserAuth saved = repository.save(user);

        return new AuthResponse("test-token", saved.getId(), saved.getUsername());
    }

    public AuthResponse login(LoginRequest request) {
        UserAuth user = repository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!request.password().equals(user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return new AuthResponse("test-token", user.getId(), user.getUsername());
    }
}