package com.ai.service;

import com.ai.entity.Chapter;
import com.ai.entity.Story;
import com.ai.repository.ChapterRepository;
import com.ai.repository.StoryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    private final ChatClient chatClient;
    private final StoryRepository storyRepository;
    private final ChapterRepository chapterRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public String importStory(String content) {
        try {
            String prompt = """
                Parse the following story text and extract structured information.
                Return ONLY valid JSON with this exact format:
                {
                    "title": "Story Title",
                    "author": "Author Name",
                    "description": "Story summary (2-3 sentences)",
                    "category": "Category",
                    "chapters": [
                        {
                            "title": "Chapter 1 Title",
                            "content": "Full chapter content"
                        }
                    ]
                }
                
                Story text:
                %s
                """.formatted(content.length() > 8000 ? content.substring(0, 8000) : content);

            log.info("Sending prompt to AI for story parsing...");

            String jsonResponse = chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .user(prompt)
                    .call()
                    .content();

            log.info("AI Response received: {}", jsonResponse);

            // Clean response
            jsonResponse = cleanJsonResponse(jsonResponse);

            return parseAndSaveStory(jsonResponse);

        } catch (Exception e) {
            log.error("Error importing story with AI", e);
            throw new RuntimeException("AI import failed: " + e.getMessage());
        }
    }

    @Transactional
    public String importStoriesWithChapters(MultipartFile file) {
        try {
            String content = new String(file.getBytes());

            String prompt = """
                The following text may contain multiple stories.
                Parse it and return a JSON array:
                [
                    {
                        "title": "Story Title",
                        "author": "Author Name",
                        "description": "Story description",
                        "category": "Category",
                        "chapters": [
                            {
                                "title": "Chapter Title",
                                "content": "Chapter content"
                            }
                        ]
                    }
                ]
                
                Text content:
                %s
                """.formatted(content.length() > 20000 ? content.substring(0, 20000) : content);

            String jsonResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            jsonResponse = cleanJsonResponse(jsonResponse);

            JsonNode storiesArray = objectMapper.readTree(jsonResponse);
            List<String> results = new ArrayList<>();

            for (JsonNode storyNode : storiesArray) {
                try {
                    String result = parseAndSaveStory(storyNode.toString());
                    results.add(result);
                } catch (Exception e) {
                    log.error("Error importing individual story", e);
                    results.add("Failed: " + e.getMessage());
                }
            }

            return String.format("Import completed. Success: %d", results.size());

        } catch (Exception e) {
            log.error("Error importing multiple stories", e);
            throw new RuntimeException("Failed to import stories: " + e.getMessage());
        }
    }

    private String parseAndSaveStory(String jsonResponse) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(jsonResponse);

        Story story = new Story();
        story.setTitle(root.get("title").asText());
        story.setAuthor(root.get("author").asText());
        story.setDescription(root.get("description").asText());
        story.setCategory(root.get("category").asText());
        story.setStatus(Story.Status.ONGOING);
        story.setCreatedAt(LocalDateTime.now());
        story.setUpdatedAt(LocalDateTime.now());
        story.setViewCount(0L);
        story.setTotalChapters(0);

        Story savedStory = storyRepository.save(story);

        JsonNode chapters = root.get("chapters");
        List<Chapter> chapterList = new ArrayList<>();

        for (int i = 0; i < chapters.size(); i++) {
            JsonNode chapterNode = chapters.get(i);

            Chapter chapter = new Chapter();
            chapter.setStory(savedStory);
            chapter.setTitle(chapterNode.get("title").asText());
            chapter.setContent(chapterNode.get("content").asText());
            chapter.setChapterNumber(i + 1);
            chapter.setViewCount(0L);
            chapter.setCreatedAt(LocalDateTime.now());

            chapterList.add(chapter);
        }

        chapterRepository.saveAll(chapterList);

        savedStory.setTotalChapters(chapterList.size());
        storyRepository.save(savedStory);

        return String.format("Imported: '%s' with %d chapters",
                savedStory.getTitle(), savedStory.getTotalChapters());
    }

    private String cleanJsonResponse(String response) {
        // Remove code block markers if present
        response = response.replace("```json", "").replace("```", "");

        // Find first '{' or '['
        int startIndex = Math.max(response.indexOf('{'), response.indexOf('['));
        if (startIndex > 0) {
            response = response.substring(startIndex);
        }

        // Find last '}' or ']'
        int endIndex = Math.max(response.lastIndexOf('}'), response.lastIndexOf(']'));
        if (endIndex > 0 && endIndex < response.length() - 1) {
            response = response.substring(0, endIndex + 1);
        }

        return response.trim();
    }
}