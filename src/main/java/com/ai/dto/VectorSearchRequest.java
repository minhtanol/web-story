package com.ai.dto;

import lombok.Data;

@Data
public class VectorSearchRequest {
    private String query;
    private int topK = 10;
    private double similarityThreshold = 0.3;
    private String[] filters;
    private boolean includeMetadata = true;
}