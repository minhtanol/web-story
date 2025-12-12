package com.ai.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "chapters")
@Data
public class Chapter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Integer chapterNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    private Long viewCount = 0L;

    private LocalDateTime createdAt = LocalDateTime.now();
}