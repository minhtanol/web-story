//package com.ai.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "reading_history")
//@Data
//public class ReadingHistory {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "story_id", nullable = false)
//    private Story story;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "chapter_id")
//    private Chapter chapter;
//
//    private LocalDateTime readAt = LocalDateTime.now();
//    private Integer lastChapterRead = 1;
//}