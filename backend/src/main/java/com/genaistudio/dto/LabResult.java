package com.genaistudio.dto;

import java.util.Map;

public record LabResult(
        String variant,
        String output,
        Map<String, Object> settings,
        Double score,
        long latencyMs,
        int tokenCount,
        Long evaluationId
) {}
