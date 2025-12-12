package com.ai.controller.api;

import com.ai.dto.ApiResponse;
import com.ai.dto.StoryDTO;
import com.ai.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<List<StoryDTO>>> getFavoriteStories(
            @RequestHeader("Authorization") String token) {

        List<StoryDTO> favorites = userService.getFavoriteStories(token);
        return ResponseEntity.ok(ApiResponse.success(favorites));
    }

    @PostMapping("/favorites/{storyId}")
    public ResponseEntity<ApiResponse<String>> addToFavorites(
            @RequestHeader("Authorization") String token,
            @PathVariable Long storyId) {

        userService.addToFavorites(token, storyId);
        return ResponseEntity.ok(ApiResponse.success("Added to favorites"));
    }

    @DeleteMapping("/favorites/{storyId}")
    public ResponseEntity<ApiResponse<String>> removeFromFavorites(
            @RequestHeader("Authorization") String token,
            @PathVariable Long storyId) {

        userService.removeFromFavorites(token, storyId);
        return ResponseEntity.ok(ApiResponse.success("Removed from favorites"));
    }

    @GetMapping("/reading-history")
    public ResponseEntity<ApiResponse<List<StoryDTO>>> getReadingHistory(
            @RequestHeader("Authorization") String token) {

        List<StoryDTO> history = userService.getReadingHistory(token);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @PostMapping("/reading-history/{storyId}")
    public ResponseEntity<ApiResponse<String>> updateReadingHistory(
            @RequestHeader("Authorization") String token,
            @PathVariable Long storyId,
            @RequestParam Integer chapterNumber) {

        userService.updateReadingHistory(token, storyId, chapterNumber);
        return ResponseEntity.ok(ApiResponse.success("Reading history updated"));
    }
}