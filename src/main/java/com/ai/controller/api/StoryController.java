package com.ai.controller.api;

import com.ai.dto.ApiResponse;
import com.ai.dto.ChapterCreateDTO;
import com.ai.dto.ChapterDTO;
import com.ai.dto.PagedResponse;
import com.ai.dto.StoryCreateDTO;
import com.ai.dto.StoryDTO;
import com.ai.dto.StoryUpdateDTO;
import com.ai.service.StoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/stories")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StoryController {

    private final StoryService storyService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<StoryDTO>>> getAllStories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Page<StoryDTO> stories = storyService.getAllStories(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(stories)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StoryDTO>> getStoryById(@PathVariable Long id) {
        StoryDTO story = storyService.getStoryById(id);
        return ResponseEntity.ok(ApiResponse.success(story));
    }

    @GetMapping("/{id}/chapters")
    public ResponseEntity<ApiResponse<List<ChapterDTO>>> getStoryChapters(@PathVariable Long id) {
        List<ChapterDTO> chapters = storyService.getStoryChapters(id);
        return ResponseEntity.ok(ApiResponse.success(chapters));
    }

    @GetMapping("/{storyId}/chapters/{chapterNumber}")
    public ResponseEntity<ApiResponse<ChapterDTO>> getChapter(
            @PathVariable Long storyId,
            @PathVariable Integer chapterNumber) {

        ChapterDTO chapter = storyService.getChapter(storyId, chapterNumber);
        return ResponseEntity.ok(ApiResponse.success(chapter));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoryDTO>> createStory(
            @Valid @RequestBody StoryCreateDTO storyDTO) {

        StoryDTO createdStory = storyService.createStory(storyDTO, null);
        return ResponseEntity.ok(ApiResponse.success("Truyện đã được tạo", createdStory));
    }

    @PostMapping(value = "/with-cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoryDTO>> createStoryWithCover(
            @RequestPart("story") @Valid StoryCreateDTO storyDTO,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {

        StoryDTO createdStory = storyService.createStory(storyDTO, coverImage);
        return ResponseEntity.ok(ApiResponse.success("Truyện đã được tạo", createdStory));
    }

    @PostMapping("/{id}/chapters")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ChapterDTO>> addChapter(
            @PathVariable Long id,
            @Valid @RequestBody ChapterCreateDTO chapterDTO) {

        ChapterDTO createdChapter = storyService.addChapter(id, chapterDTO);
        return ResponseEntity.ok(ApiResponse.success("Chương đã được thêm", createdChapter));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoryDTO>> updateStory(
            @PathVariable Long id,
            @Valid @RequestBody StoryUpdateDTO storyDTO) {

        StoryDTO updatedStory = storyService.updateStory(id, storyDTO, null);
        return ResponseEntity.ok(ApiResponse.success("Truyện đã được cập nhật", updatedStory));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteStory(@PathVariable Long id) {
        storyService.deleteStory(id);
        return ResponseEntity.ok(ApiResponse.success("Truyện đã được xóa"));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> getStatistics() {
        Object stats = storyService.getStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
