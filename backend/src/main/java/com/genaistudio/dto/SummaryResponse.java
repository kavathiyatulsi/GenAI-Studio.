package com.genaistudio.dto;

import java.util.List;

public record SummaryResponse(Long id, Long documentId, String summary, List<String> keyPoints) {}
