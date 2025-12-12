package com.ai.service;

import com.ai.dto.AuthRequestDTO;
import com.ai.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final Map<String, User> userStore = new ConcurrentHashMap<>();

    public User register(AuthRequestDTO request) {
        if (userStore.values().stream()
                .anyMatch(u -> u.getUsername().equals(request.getUsername()))) {
            throw new AuthenticationException("Username already exists");
        }

        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getUsername() + "@example.com");
        user.setFullName(request.getUsername());
        user.setRole(User.Role.USER);
        user.setCreatedAt(LocalDateTime.now());

        userStore.put(user.getId(), user);
        return user;
    }

    public User authenticate(AuthRequestDTO request) {
        User user = userStore.values().stream()
                .filter(u -> u.getUsername().equals(request.getUsername()))
                .findFirst()
                .orElseThrow(() -> new AuthenticationException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationException("Invalid credentials");
        }

        return user;
    }

    public User findByUsername(String username) {
        return userStore.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
}