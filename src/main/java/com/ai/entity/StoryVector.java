//package com.ai.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//
//@Entity
//@Table(name = "story_vectors")
//@Data
//public class StoryVector {
//    @Id
//    private String id; // Qdrant vector ID
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "story_id", nullable = false)
//    private Story story;
//
//    @Column(columnDefinition = "TEXT")
//    private String content;
//
//    @Column(name = "embedding_type")
//    private String type; // TITLE, DESCRIPTION, CONTENT
//}