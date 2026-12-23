package com.genaistudio.dto;

public record ChatResponse(String answer, Long evaluationId, long latencyMs, int tokenCount) {}
