package com.ai.controller.api;


import com.ai.dto.ApiResponse;
import com.ai.dto.PagedResponse;
import com.ai.dto.StoryDTO;
import com.ai.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/keyword")
    public ResponseEntity<ApiResponse<PagedResponse<StoryDTO>>> searchByKeyword(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<StoryDTO> results = searchService.searchByKeyword(q, page, size);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(results)));
    }

    @GetMapping("/semantic")
    public ResponseEntity<ApiResponse<List<StoryDTO>>> semanticSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int limit) {

        List<StoryDTO> results = searchService.semanticSearch(query, limit);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getAllCategories() {
        List<String> categories = searchService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/authors")
    public ResponseEntity<ApiResponse<List<String>>> getAllAuthors() {
        List<String> authors = searchService.getAllAuthors();
        return ResponseEntity.ok(ApiResponse.success(authors));
    }

    @GetMapping("/advanced")
    public ResponseEntity<ApiResponse<PagedResponse<StoryDTO>>> advancedSearch(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<StoryDTO> results = searchService.advancedSearch(category, author, status, page, size);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(results)));
    }
}