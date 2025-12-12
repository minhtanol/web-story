package com.ai.service;

import com.ai.entity.Story;
import com.ai.entity.Chapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static org.apache.poi.poifs.macros.Module.ModuleType.Document;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final VectorStore vectorStore;
    private final StoryService storyService;

    @Transactional
    public void indexStory(Story story) {
        try {
            Document document = createStoryDocument(story);
            vectorStore.add(List.of(document));

            log.info("Indexed story in vector store: {} - {}", story.getId(), story.getTitle());

        } catch (Exception e) {
            log.error("Failed to index story: {}", story.getId(), e);
        }
    }

    public List<Document> semanticSearch(String query, int topK) {
        try {
            SearchRequest request = SearchRequest.builder()
                    .query(query)
                    .topK(topK)
                    .similarityThreshold(0.3)
                    .build();

            return vectorStore.similaritySearch(request);

        } catch (Exception e) {
            log.error("Semantic search failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private Document createStoryDocument(Story story) {
        String text = buildStoryText(story);

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("id", story.getId().toString());
        metadata.put("type", "story");
        metadata.put("storyId", story.getId().toString());
        metadata.put("title", story.getTitle());
        metadata.put("author", story.getAuthor());
        metadata.put("category", story.getCategory());
        metadata.put("status", story.getStatus().name());
        metadata.put("viewCount", story.getViewCount());
        metadata.put("chapters", story.getTotalChapters());
        metadata.put("createdAt", story.getCreatedAt().toString());

        return new Document(text, metadata);
    }

    private String buildStoryText(Story story) {
        StringBuilder builder = new StringBuilder();
        builder.append("Title: ").append(story.getTitle()).append("\n");
        builder.append("Author: ").append(story.getAuthor()).append("\n");
        builder.append("Category: ").append(story.getCategory()).append("\n");

        if (story.getDescription() != null && !story.getDescription().isEmpty()) {
            builder.append("Description: ").append(story.getDescription()).append("\n");
        }

        return builder.toString();
    }
}