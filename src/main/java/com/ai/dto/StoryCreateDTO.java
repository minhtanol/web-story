package com.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StoryCreateDTO {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Author is required")
    private String author;

    @NotBlank(message = "Category is required")
    private String category;

    private String status = "ONGOING";
}
