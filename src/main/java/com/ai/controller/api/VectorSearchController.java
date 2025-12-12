package com.ai.controller.api;

import com.ai.dto.ApiResponse;
import com.ai.dto.VectorSearchRequest;
import com.ai.dto.VectorSearchResult;
import com.ai.entity.Story;
import com.ai.service.QdrantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vector")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VectorSearchController {

    private final QdrantService qdrantService;

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<VectorSearchResult>>> semanticSearch(
            @RequestBody VectorSearchRequest request) {

        List<VectorSearchResult> results = qdrantService.semanticSearch(request);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/similar/{storyId}")
    public ResponseEntity<ApiResponse<List<Story>>> findSimilarStories(
            @PathVariable Long storyId,
            @RequestParam(defaultValue = "5") int limit) {

        List<Story> similarStories = qdrantService.findSimilarStories(storyId, limit);
        return ResponseEntity.ok(ApiResponse.success(similarStories));
    }

    @GetMapping("/hybrid")
    public ResponseEntity<ApiResponse<List<Story>>> hybridSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {

        List<Story> results = qdrantService.hybridSearch(query, limit);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @PostMapping("/reindex")
    public ResponseEntity<ApiResponse<String>> reindexAll() {
        qdrantService.reindexAllStories();
        return ResponseEntity.ok(ApiResponse.success("Reindexing started"));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = qdrantService.getQdrantStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
