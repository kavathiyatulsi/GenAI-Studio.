package com.genaistudio.service;

import com.genaistudio.dto.GenerationRequest;
import com.genaistudio.dto.GenerationResponse;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TextGenerationService {
    private final EvalyService evalyService;

    public TextGenerationService(EvalyService evalyService) {
        this.evalyService = evalyService;
    }

    public GenerationResponse generate(GenerationRequest request) {
        String role = valueOr(request.role(), "a helpful assistant");
        String tone = valueOr(request.tone(), "clear and concise");
        Map<String, Object> settings = settings(request.temperature(), request.maxTokens());
        settings.put("role", role);
        settings.put("tone", tone);

        EvalyService.RecordedCompletion result = evalyService.completeAndRecord(
                "text-generation",
                "You are " + role + ". Respond in a " + tone + " tone.",
                request.prompt(),
                settings,
                request.reference()
        );
        return new GenerationResponse(result.output(), result.evaluationId(), result.score(),
                result.latencyMs(), result.tokenCount());
    }

    static Map<String, Object> settings(Double temperature, Integer maxTokens) {
        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("temperature", temperature == null ? 0.7 : temperature);
        settings.put("maxTokens", maxTokens == null ? 512 : maxTokens);
        return settings;
    }

    private String valueOr(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
