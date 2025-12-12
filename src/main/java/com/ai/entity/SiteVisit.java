//package com.ai.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "site_visits")
//@Data
//public class SiteVisit {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String ipAddress;
//    private String userAgent;
//    private String pageVisited;
//
//    @Column(nullable = false)
//    private LocalDateTime visitedAt = LocalDateTime.now();
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id")
//    private User user;
//}