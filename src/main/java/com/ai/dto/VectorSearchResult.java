package com.ai.dto;

import com.ai.entity.Story;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VectorSearchResult {
    private String content;
    private Map<String, Object> metadata;
    private Double score;
    private Story story;
}