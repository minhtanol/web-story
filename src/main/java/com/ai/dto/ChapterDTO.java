package com.ai.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChapterDTO {
    private Long id;
    private String title;
    private Integer chapterNumber;
    private String content;
    private Long viewCount;
    private Long storyId;
    private String storyTitle;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
