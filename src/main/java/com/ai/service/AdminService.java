package com.ai.service;

import com.ai.dto.AnalyticsDTO;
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
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final SiteVisitRepository siteVisitRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;
    private final AIService aiService;
    private final FileStorageService fileStorageService;

    public Map<String, Object> getDashboardStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekAgo = now.minusDays(7);
        LocalDateTime monthAgo = now.minusDays(30);

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalVisits", siteVisitRepository.count());
        stats.put("weeklyVisits", siteVisitRepository.countByVisitedAtBetween(weekAgo, now));
        stats.put("monthlyVisits", siteVisitRepository.countByVisitedAtBetween(monthAgo, now));
        stats.put("uniqueVisitors", siteVisitRepository.countDistinctIpAddress());
        stats.put("totalStories", storyRepository.count());
        stats.put("totalChapters", Optional.ofNullable(storyRepository.sumTotalChapters()).orElse(0L));
        stats.put("totalUsers", userRepository.count());

        stats.put("popularStories", storyRepository.findTop5ByOrderByViewCountDesc()
                .stream()
                .map(story -> Map.of(
                        "id", story.getId(),
                        "title", story.getTitle(),
                        "views", story.getViewCount()
                ))
                .collect(Collectors.toList()));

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
        analytics.setTotalVisits(siteVisitRepository.countByVisitedAtBetween(start, end));
        analytics.setUniqueVisitors(siteVisitRepository.countDistinctIpAddressByVisitedAtBetween(start, end));

        List<Object[]> popularPages = siteVisitRepository.findPopularPages(start, end, 10);
        analytics.setPopularPages(popularPages.stream()
                .map(arr -> Map.of("page", arr[0], "visits", arr[1]))
                .collect(Collectors.toList()));

        analytics.setNewUsers(userRepository.countByCreatedAtBetween(start, end));
        analytics.setNewStories(storyRepository.countByCreatedAtBetween(start, end));
        analytics.setNewChapters(Math.toIntExact(Optional.ofNullable(
                storyRepository.sumNewChapters(start, end)).orElse(0L)));

        return analytics;
    }

    public String importStoriesFromFile(MultipartFile file, boolean extractChapters) {
        try {
            String content = fileStorageService.extractTextFromFile(file);

            if (extractChapters) {
                return aiService.importStoriesWithChapters(file);
            } else {
                return aiService.importStory(content);
            }
        } catch (Exception e) {
            log.error("Error importing stories from file", e);
            return "Import failed: " + e.getMessage();
        }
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
                // Generate embedding logic here
                successCount++;
            } catch (Exception e) {
                log.error("Error generating embedding for story: {}", story.getId(), e);
                errorCount++;
            }
        }

        return String.format("Embeddings generated for %d stories. Failed: %d", successCount, errorCount);
    }
}