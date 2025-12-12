package com.ai.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * In-memory User model (no JPA annotations)
 * Data stored in Qdrant metadata
 */
@Data
public class User {

    private String id; // UUID
    private String username;
    private String password;
    private String email;
    private String fullName;
    private Role role = Role.USER;
    private LocalDateTime createdAt = LocalDateTime.now();

    // Stored as references (IDs only)
    private Set<String> favoriteStoryIds = new HashSet<>();
    private Set<String> readingHistoryIds = new HashSet<>();

    public enum Role {
        USER, ADMIN
    }
}