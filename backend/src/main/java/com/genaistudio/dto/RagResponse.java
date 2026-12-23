package com.genaistudio.dto;

import java.util.List;

public record RagResponse(
        String answer,
        List<UsedChunk> usedChunks,
        boolean grounded,
        String confidence,
        Long evaluationId
) {
    public record UsedChunk(int position, String text, int overlapScore) {}
}
