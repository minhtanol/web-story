package com.ai.dto;

import lombok.Data;

@Data
public class SearchRequestDTO {
    private String keyword;
    private String category;
    private String status;
    private String author;
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";
}
