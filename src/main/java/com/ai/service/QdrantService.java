package com.ai.service;

import com.ai.dto.VectorSearchRequest;
import com.ai.dto.VectorSearchResult;
import com.ai.entity.Chapter;
import com.ai.entity.Story;
import com.ai.repository.StoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QdrantService {

    private final VectorStore vectorStore;
    private final StoryRepository storyRepository;

    @Transactional
    public void indexStory(Story story) {
        try {
            Document storyDoc = createStoryDocument(story);
            vectorStore.add(List.of(storyDoc));
            log.info("Story indexed in Qdrant: {} - {}", story.getId(), story.getTitle());
        } catch (Exception e) {
            log.error("Failed to index story in Qdrant: {}", story.getId(), e);
            throw new RuntimeException("Story indexing failed", e);
        }
    }

    @Transactional
    public void indexChapter(Chapter chapter) {
        try {
            Document chapterDoc = createChapterDocument(chapter);
            vectorStore.add(List.of(chapterDoc));
            log.info("Chapter indexed in Qdrant: {} - {}", chapter.getId(), chapter.getTitle());
        } catch (Exception e) {
            log.error("Failed to index chapter in Qdrant: {}", chapter.getId(), e);
            throw new RuntimeException("Chapter indexing failed", e);
        }
    }

    @Transactional
    public void bulkIndexStories(List<Story> stories) {
        try {
            List<Document> documents = stories.stream()
                    .map(this::createStoryDocument)
                    .collect(Collectors.toList());
            vectorStore.add(documents);
            log.info("Bulk indexed {} stories in Qdrant", stories.size());
        } catch (Exception e) {
            log.error("Failed to bulk index stories", e);
            throw new RuntimeException("Bulk indexing failed", e);
        }
    }

    public List<VectorSearchResult> semanticSearch(VectorSearchRequest request) {
        try {
            SearchRequest searchRequest = SearchRequest.query(request.getQuery())
                    .withTopK(request.getTopK())
                    .withSimilarityThreshold(request.getSimilarityThreshold());

            List<Document> results = vectorStore.similaritySearch(searchRequest);

            return results.stream()
                    .map(this::mapToSearchResult)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Semantic search failed", e);
            return Collections.emptyList();
        }
    }

    public List<Story> findSimilarStories(Long storyId, int limit) {
        try {
            Story story = storyRepository.findById(storyId).orElse(null);
            if (story == null) {
                return Collections.emptyList();
            }

            String query = story.getDescription() != null ?
                    story.getDescription() : story.getTitle();

            SearchRequest searchRequest = SearchRequest.query(query)
                    .withTopK(limit + 1)
                    .withSimilarityThreshold(0.3);

            List<Document> results = vectorStore.similaritySearch(searchRequest);

            return results.stream()
                    .filter(doc -> doc.getMetadata().containsKey("storyId"))
                    .map(doc -> Long.parseLong(doc.getMetadata().get("storyId").toString()))
                    .filter(id -> !id.equals(storyId))
                    .distinct()
                    .map(id -> storyRepository.findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .limit(limit)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to find similar stories", e);
            return Collections.emptyList();
        }
    }

    public List<Story> hybridSearch(String query, int limit) {
        try {
            SearchRequest searchRequest = SearchRequest.query(query)
                    .withTopK(limit * 2)
                    .withSimilarityThreshold(0.2);

            List<Document> semanticResults = vectorStore.similaritySearch(searchRequest);

            Set<Long> semanticStoryIds = semanticResults.stream()
                    .filter(doc -> doc.getMetadata().containsKey("storyId"))
                    .map(doc -> Long.parseLong(doc.getMetadata().get("storyId").toString()))
                    .collect(Collectors.toSet());

            if (!semanticStoryIds.isEmpty()) {
                return semanticStoryIds.stream()
                        .map(id -> storyRepository.findById(id).orElse(null))
                        .filter(Objects::nonNull)
                        .limit(limit)
                        .collect(Collectors.toList());
            }

            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Hybrid search failed", e);
            return Collections.emptyList();
        }
    }

    @Transactional
    public void deleteStoryIndex(Long storyId) {
        try {
            log.info("Story deletion from Qdrant requested for ID: {}", storyId);
        } catch (Exception e) {
            log.error("Failed to delete story from Qdrant: {}", storyId, e);
        }
    }

    public Map<String, Object> getQdrantStats() {
        Map<String, Object> stats = new HashMap<>();
        try {
            stats.put("vectorStore", "Qdrant");
            stats.put("status", "connected");
            stats.put("timestamp", new Date());
        } catch (Exception e) {
            log.error("Failed to get Qdrant stats", e);
            stats.put("error", e.getMessage());
        }
        return stats;
    }

    public void reindexAllStories() {
        try {
            List<Story> stories = storyRepository.findAll();
            bulkIndexStories(stories);
            log.info("Reindexed {} stories in Qdrant", stories.size());
        } catch (Exception e) {
            log.error("Failed to reindex stories", e);
            throw new RuntimeException("Reindexing failed", e);
        }
    }

    private Document createStoryDocument(Story story) {
        String text = buildStoryText(story);

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("storyId", story.getId().toString());
        metadata.put("type", "STORY");
        metadata.put("title", story.getTitle());
        metadata.put("author", story.getAuthor());
        metadata.put("category", story.getCategory());
        metadata.put("status", story.getStatus().name());
        metadata.put("views", story.getViewCount());
        metadata.put("chapters", story.getTotalChapters());
        metadata.put("createdAt", story.getCreatedAt().toString());

        return new Document(text, metadata);
    }

    private Document createChapterDocument(Chapter chapter) {
        String content = chapter.getContent();
        if (content.length() > 1000) {
            content = content.substring(0, 1000) + "...";
        }

        String text = String.format(
                "Chapter: %s. Number: %d. Story: %s. Content: %s",
                chapter.getTitle(),
                chapter.getChapterNumber(),
                chapter.getStory().getTitle(),
                content
        );

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("storyId", chapter.getStory().getId().toString());
        metadata.put("chapterId", chapter.getId().toString());
        metadata.put("type", "CHAPTER");
        metadata.put("title", chapter.getTitle());
        metadata.put("chapterNumber", chapter.getChapterNumber());
        metadata.put("storyTitle", chapter.getStory().getTitle());

        return new Document(text, metadata);
    }

    private String buildStoryText(Story story) {
        StringBuilder text = new StringBuilder();
        text.append("Title: ").append(story.getTitle()).append(". ");
        text.append("Author: ").append(story.getAuthor()).append(". ");
        text.append("Category: ").append(story.getCategory()).append(". ");

        if (story.getDescription() != null && !story.getDescription().isEmpty()) {
            text.append("Description: ").append(story.getDescription()).append(". ");
        }

        if (story.getTotalChapters() > 0) {
            text.append("Chapters: ").append(story.getTotalChapters()).append(". ");
        }

        return text.toString();
    }

    private VectorSearchResult mapToSearchResult(Document document) {
        VectorSearchResult result = new VectorSearchResult();
        result.setContent(document.getContent());
        result.setMetadata(document.getMetadata());

        if (document.getMetadata().containsKey("storyId")) {
            Long storyId = Long.parseLong(document.getMetadata().get("storyId").toString());
            Story story = storyRepository.findById(storyId).orElse(null);
            result.setStory(story);
        }

        return result;
    }
}