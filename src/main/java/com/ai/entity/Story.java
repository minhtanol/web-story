package com.ai.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory Story model (no JPA annotations)
 * Data stored in Qdrant vector database
 */
@Data
@NoArgsConstructor
public class Story {

    private String id; // UUID stored in Qdrant
    private String title;
    private String description;
    private String author;
    private String category;
    private String coverImage;
    private Status status = Status.ONGOING;
    private Integer totalChapters = 0;
    private Long viewCount = 0L;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private List<Chapter> chapters = new ArrayList<>();

    public enum Status {
        ONGOING, COMPLETED, DROPPED
    }

    // Constructor with ID
    public Story(String id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}