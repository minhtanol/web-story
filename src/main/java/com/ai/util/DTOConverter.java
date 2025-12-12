package com.ai.util;

import com.ai.dto.StoryDTO;
import com.ai.dto.ChapterDTO;
import com.ai.entity.Story;
import com.ai.entity.Chapter;
import org.springframework.stereotype.Component;

@Component
public class DTOConverter {

    public StoryDTO toStoryDTO(Story story) {
        if (story == null) return null;

        StoryDTO dto = new StoryDTO();
        dto.setId(story.getId());
        dto.setTitle(story.getTitle());
        dto.setDescription(story.getDescription());
        dto.setAuthor(story.getAuthor());
        dto.setCategory(story.getCategory());
        dto.setCoverImage(story.getCoverImage());
        dto.setStatus(story.getStatus());
        dto.setTotalChapters(story.getTotalChapters());
        dto.setViewCount(story.getViewCount());
        dto.setCreatedAt(story.getCreatedAt());
        dto.setUpdatedAt(story.getUpdatedAt());

        return dto;
    }

    public ChapterDTO toChapterDTO(Chapter chapter) {
        if (chapter == null) return null;

        ChapterDTO dto = new ChapterDTO();
        dto.setId(chapter.getId());
        dto.setTitle(chapter.getTitle());
        dto.setChapterNumber(chapter.getChapterNumber());
        dto.setContent(chapter.getContent());
        dto.setViewCount(chapter.getViewCount());
        dto.setCreatedAt(chapter.getCreatedAt());

        if (chapter.getStory() != null) {
            dto.setStoryId(chapter.getStory().getId());
            dto.setStoryTitle(chapter.getStory().getTitle());
        }

        return dto;
    }
}
