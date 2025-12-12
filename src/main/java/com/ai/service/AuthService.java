package com.ai.service;

import com.ai.dto.AuthRequestDTO;
import com.ai.entity.User;
import com.ai.exception.AuthenticationException;
import com.ai.repository.QdrantUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final QdrantUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(AuthRequestDTO request) {
        // Check if username exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AuthenticationException("Username already exists");
        }

        // Check if email exists
        if (userRepository.existsByEmail(request.getUsername() + "@storyweb.com")) {
            throw new AuthenticationException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getUsername() + "@storyweb.com");
        user.setFullName(request.getUsername());
        user.setRole(User.Role.USER);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public User authenticate(AuthRequestDTO request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationException("Invalid username or password");
        }

        return user;
    }
}
