package com.ai.service;

import com.ai.dto.AnalyticsDTO;
import com.ai.entity.SiteVisit;
import com.ai.entity.Story;
import com.ai.entity.User;
import com.ai.repository.SiteVisitRepository;
import com.ai.repository.StoryRepository;
import com.ai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final SiteVisitRepository siteVisitRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;
    private final StoryService storyService;
    private final AIService aiService;

    public Map<String, Object> getDashboardStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekAgo = now.minusDays(7);
        LocalDateTime monthAgo = now.minusDays(30);

        Map<String, Object> stats = new HashMap<>();

        // Visit statistics
        stats.put("totalVisits", siteVisitRepository.count());
        stats.put("weeklyVisits", siteVisitRepository.countByVisitedAtBetween(weekAgo, now));
        stats.put("monthlyVisits", siteVisitRepository.countByVisitedAtBetween(monthAgo, now));

        // Unique visitors
        stats.put("uniqueVisitors", siteVisitRepository.countDistinctIpAddress());

        // Content statistics
        stats.put("totalStories", storyRepository.count());
        stats.put("totalChapters", storyRepository.sumTotalChapters());
        stats.put("totalUsers", userRepository.count());

        // Popular stories
        stats.put("popularStories", storyRepository.findTop5ByOrderByViewCountDesc()
                .stream()
                .map(story -> Map.of(
                        "id", story.getId(),
                        "title", story.getTitle(),
                        "views", story.getViewCount()
                ))
                .collect(Collectors.toList()));

        // Daily visits for the last 7 days
        List<Object[]> dailyVisits = siteVisitRepository.getDailyVisits(weekAgo, now);
        stats.put("dailyVisits", dailyVisits.stream()
                .map(arr -> Map.of("date", arr[0], "count", arr[1]))
                .collect(Collectors.toList()));

        return stats;
    }

    public AnalyticsDTO getAnalytics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        AnalyticsDTO analytics = new AnalyticsDTO();
        analytics.setStartDate(startDate);
        analytics.setEndDate(endDate);

        // Visit statistics
        analytics.setTotalVisits(siteVisitRepository.countByVisitedAtBetween(start, end));
        analytics.setUniqueVisitors(siteVisitRepository.countDistinctIpAddressByVisitedAtBetween(start, end));

        // Popular pages
        List<Object[]> popularPages = siteVisitRepository.findPopularPages(start, end, 10);
        analytics.setPopularPages(popularPages.stream()
                .map(arr -> Map.of("page", arr[0], "visits", arr[1]))
                .collect(Collectors.toList()));

        // User demographics
        analytics.setNewUsers(userRepository.countByCreatedAtBetween(start, end));

        // Content statistics
        analytics.setNewStories(storyRepository.countByCreatedAtBetween(start, end));
        analytics.setNewChapters(storyRepository.sumNewChapters(start, end));

        return analytics;
    }

    public String importStoriesFromFile(MultipartFile file, boolean extractChapters) {
        try {
            // Parse file content
            String content = parseFileContent(file);

            if (extChapters) {
                // Use AI to extract structured story with chapters
                return aiService.importStoriesWithChapters(content);
            } else {
                // Import single story
                return aiService.importStory(content);
            }

        } catch (Exception e) {
            log.error("Error importing stories from file", e);
            return "Import failed: " + e.getMessage();
        }
    }

    private String parseFileContent(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();

        if (filename.endsWith(".txt")) {
            return new String(file.getBytes());
        } else if (filename.endsWith(".pdf")) {
            // PDF parsing logic
            return "PDF content extraction not implemented";
        } else if (filename.endsWith(".docx")) {
            // DOCX parsing logic
            return "DOCX content extraction not implemented";
        }

        throw new UnsupportedOperationException("Unsupported file format: " + filename);
    }

    public Map<String, Object> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> usersPage = userRepository.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("users", usersPage.getContent());
        response.put("currentPage", usersPage.getNumber());
        response.put("totalItems", usersPage.getTotalElements());
        response.put("totalPages", usersPage.getTotalPages());

        return response;
    }

    public String generateAllEmbeddings() {
        List<Story> stories = storyRepository.findAll();

        int successCount = 0;
        int errorCount = 0;

        for (Story story : stories) {
            try {
                storyService.generateAndStoreEmbedding(story);
                successCount++;
            } catch (Exception e) {
                log.error("Error generating embedding for story: {}", story.getId(), e);
                errorCount++;
            }
        }

        return String.format("Embeddings generated for %d stories. Failed: %d", successCount, errorCount);
    }
}
