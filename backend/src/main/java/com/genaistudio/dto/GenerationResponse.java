package com.genaistudio.dto;

public record GenerationResponse(
        String output,
        Long evaluationId,
        Double score,
        long latencyMs,
        int tokenCount
) {}
