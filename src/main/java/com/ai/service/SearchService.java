package com.ai.service;

import com.ai.dto.StoryDTO;
import com.ai.entity.Story;
import com.ai.repository.StoryRepository;
import com.ai.util.DTOConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final StoryRepository storyRepository;
    private final DTOConverter dtoConverter;
    private final QdrantService qdrantService;

    public Page<StoryDTO> searchByKeyword(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Story> stories = storyRepository.searchByKeyword(keyword, pageable);
        return stories.map(dtoConverter::toStoryDTO);
    }

    public List<StoryDTO> semanticSearch(String query, int limit) {
        try {
            List<Story> stories = qdrantService.hybridSearch(query, limit);
            return stories.stream()
                    .map(dtoConverter::toStoryDTO)
                    .toList();
        } catch (Exception e) {
            log.error("Semantic search failed, falling back to keyword search", e);
            Page<StoryDTO> fallbackResults = searchByKeyword(query, 0, limit);
            return fallbackResults.getContent();
        }
    }

    public Page<StoryDTO> advancedSearch(String category, String author, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Specification<Story> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (author != null && !author.isEmpty()) {
                predicates.add(cb.equal(root.get("author"), author));
            }

            if (status != null && !status.isEmpty()) {
                try {
                    Story.Status storyStatus = Story.Status.valueOf(status.toUpperCase());
                    predicates.add(cb.equal(root.get("status"), storyStatus));
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid status value: {}", status);
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Story> stories = storyRepository.findAll(spec, pageable);
        return stories.map(dtoConverter::toStoryDTO);
    }

    public List<String> getAllCategories() {
        return storyRepository.findAllCategories();
    }

    public List<String> getAllAuthors() {
        return storyRepository.findAllAuthors();
    }
}