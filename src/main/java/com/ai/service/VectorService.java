package com.ai.service;

import com.ai.entity.Chapter;
import com.ai.entity.Story;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorService {

    private final VectorStore vectorStore;

    @Transactional
    public void generateAndStoreEmbedding(Story story) {
        try {
            String text = String.format(
                    "Title: %s. Author: %s. Category: %s. Description: %s",
                    story.getTitle(), story.getAuthor(), story.getCategory(), story.getDescription()
            );

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("storyId", story.getId().toString());
            metadata.put("type", "STORY");
            metadata.put("title", story.getTitle());
            metadata.put("author", story.getAuthor());
            metadata.put("category", story.getCategory());
            metadata.put("status", story.getStatus().name());

            Document document = new Document(text, metadata);
            vectorStore.add(List.of(document));

            log.info("Embedding generated for story: {}", story.getId());

        } catch (Exception e) {
            log.error("Failed to generate embedding for story: {}", story.getId(), e);
            throw new RuntimeException("Embedding generation failed", e);
        }
    }

    @Transactional
    public void generateChapterEmbedding(Chapter chapter) {
        try {
            String content = chapter.getContent();
            if (content.length() > 2000) {
                content = content.substring(0, 2000);
            }

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("storyId", chapter.getStory().getId().toString());
            metadata.put("chapterId", chapter.getId().toString());
            metadata.put("type", "CHAPTER");
            metadata.put("title", chapter.getTitle());
            metadata.put("chapterNumber", chapter.getChapterNumber());

            Document document = new Document(content, metadata);
            vectorStore.add(List.of(document));

            log.info("Embedding generated for chapter: {}", chapter.getId());

        } catch (Exception e) {
            log.error("Failed to generate embedding for chapter: {}", chapter.getId(), e);
            throw new RuntimeException("Chapter embedding failed", e);
        }
    }

    public List<Story> semanticSearch(String query, int limit) {
        try {
            // Use SearchRequest with Spring AI 1.0 API
            SearchRequest searchRequest = SearchRequest.query(query)
                    .withTopK(limit)
                    .withSimilarityThreshold(0.3);

            List<Document> results = vectorStore.similaritySearch(searchRequest);

            Set<Long> storyIds = new HashSet<>();
            for (Document doc : results) {
                String storyId = (String) doc.getMetadata().get("storyId");
                if (storyId != null) {
                    storyIds.add(Long.parseLong(storyId));
                }
            }

            // Return stories from repository
            return new ArrayList<>(); // Placeholder
        } catch (Exception e) {
            log.error("Semantic search failed", e);
            return new ArrayList<>();
        }
    }
}