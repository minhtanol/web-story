package com.ai.dto;

import com.ai.entity.Story;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StoryDTO {
    private Long id;
    private String title;
    private String description;
    private String author;
    private String category;
    private String coverImage;
    private Story.Status status;
    private Integer totalChapters;
    private Long viewCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
