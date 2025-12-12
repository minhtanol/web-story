package com.ai.dto;

import lombok.Data;

@Data
public class StoryUpdateDTO {
    private String title;
    private String description;
    private String author;
    private String category;
    private String status;
}
