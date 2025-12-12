package com.ai.service;

import com.ai.dto.StoryDTO;
import com.ai.entity.*;
import com.ai.exception.ResourceNotFoundException;
import com.ai.repository.*;
import com.ai.security.JwtService;
import com.ai.util.DTOConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    private final FavoriteStoryRepository favoriteStoryRepository;
    private final ReadingHistoryRepository readingHistoryRepository;
    private final ChapterRepository chapterRepository;
    private final JwtService jwtService;
    private final DTOConverter dtoConverter;

    public List<StoryDTO> getFavoriteStories(String token) {
        String username = jwtService.extractUsername(extractToken(token));
        User user = getUserByUsername(username);

        return favoriteStoryRepository.findByUser(user)
                .stream()
                .map(FavoriteStory::getStory)
                .map(dtoConverter::toStoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void addToFavorites(String token, Long storyId) {
        String username = jwtService.extractUsername(extractToken(token));
        User user = getUserByUsername(username);
        Story story = getStoryById(storyId);

        // Check if already in favorites
        if (favoriteStoryRepository.existsByUserAndStory(user, story)) {
            throw new RuntimeException("Story already in favorites");
        }

        FavoriteStory favorite = new FavoriteStory();
        favorite.setUser(user);
        favorite.setStory(story);
        favorite.setAddedAt(LocalDateTime.now());

        favoriteStoryRepository.save(favorite);

        log.info("User {} added story {} to favorites", username, storyId);
    }

    @Transactional
    public void removeFromFavorites(String token, Long storyId) {
        String username = jwtService.extractUsername(extractToken(token));
        User user = getUserByUsername(username);
        Story story = getStoryById(storyId);

        FavoriteStory favorite = favoriteStoryRepository.findByUserAndStory(user, story)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found in favorites"));

        favoriteStoryRepository.delete(favorite);

        log.info("User {} removed story {} from favorites", username, storyId);
    }

    public List<StoryDTO> getReadingHistory(String token) {
        String username = jwtService.extractUsername(extractToken(token));
        User user = getUserByUsername(username);

        return readingHistoryRepository.findByUserOrderByReadAtDesc(user)
                .stream()
                .map(ReadingHistory::getStory)
                .distinct()
                .map(dtoConverter::toStoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateReadingHistory(String token, Long storyId, Integer chapterNumber) {
        String username = jwtService.extractUsername(extractToken(token));
        User user = getUserByUsername(username);
        Story story = getStoryById(storyId);

        Chapter chapter = chapterRepository.findByStoryAndChapterNumber(story, chapterNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));

        // Check if reading history exists
        ReadingHistory readingHistory = readingHistoryRepository
                .findByUserAndStory(user, story)
                .orElse(new ReadingHistory());

        readingHistory.setUser(user);
        readingHistory.setStory(story);
        readingHistory.setChapter(chapter);
        readingHistory.setLastChapterRead(chapterNumber);
        readingHistory.setReadAt(LocalDateTime.now());

        readingHistoryRepository.save(readingHistory);

        log.info("Updated reading history for user {}: story {} chapter {}",
                username, storyId, chapterNumber);
    }

    public Integer getLastReadChapter(String token, Long storyId) {
        String username = jwtService.extractUsername(extractToken(token));
        User user = getUserByUsername(username);
        Story story = getStoryById(storyId);

        return readingHistoryRepository.findByUserAndStory(user, story)
                .map(ReadingHistory::getLastChapterRead)
                .orElse(1); // Default to chapter 1
    }

    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        throw new RuntimeException("Invalid authorization header");
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Story getStoryById(Long storyId) {
        return storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));
    }
}