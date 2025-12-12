package com.ai.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * In-memory Chapter model (no JPA annotations)
 * Data stored in Qdrant vector database
 */
@Data
public class Chapter {

    private String id; // UUID
    private String storyId; // Reference to Story
    private String title;
    private Integer chapterNumber;
    private String content;
    private Long viewCount = 0L;
    private LocalDateTime createdAt = LocalDateTime.now();

    // Transient reference to parent story (not stored)
    private transient Story story;
}