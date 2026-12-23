package com.genaistudio.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.genaistudio.entity.EvaluationRun;
import com.genaistudio.repository.EvaluationRunRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class EvalyService {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private final LlmService llmService;
    private final EvaluationRunRepository repository;
    private final ObjectMapper objectMapper;

    public EvalyService(LlmService llmService, EvaluationRunRepository repository, ObjectMapper objectMapper) {
        this.llmService = llmService;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public RecordedCompletion completeAndRecord(
            String task, String systemPrompt, String userPrompt,
            Map<String, Object> settings, String reference
    ) {
        long start = System.nanoTime();
        String output = llmService.complete(systemPrompt, userPrompt, settings);
        long latencyMs = (System.nanoTime() - start) / 1_000_000;
        Double score = reference == null || reference.isBlank() ? null : overlapScore(output, reference);
        int tokenCount = Math.max(1, (int) Math.ceil(
                (systemPrompt.length() + userPrompt.length() + output.length()) / 4.0
        ));
        String serializedSettings = serialize(settings);
        String recordedPrompt = "SYSTEM:\n" + systemPrompt + "\n\nUSER:\n" + userPrompt;
        EvaluationRun saved = repository.save(new EvaluationRun(
                task, recordedPrompt, serializedSettings, output, score, latencyMs, tokenCount
        ));
        return new RecordedCompletion(output, saved.getId(), score, latencyMs, tokenCount);
    }

    public List<EvaluationRun> listRuns() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    private Double overlapScore(String output, String reference) {
        Set<String> referenceWords = words(reference);
        if (referenceWords.isEmpty()) return 0.0;
        Set<String> outputWords = words(output);
        long matches = referenceWords.stream().filter(outputWords::contains).count();
        return Math.round((matches * 1000.0 / referenceWords.size())) / 1000.0;
    }

    private Set<String> words(String text) {
        Set<String> words = new HashSet<>();
        var matcher = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) words.add(matcher.group());
        return words;
    }

    private String serialize(Map<String, Object> settings) {
        try {
            return objectMapper.writeValueAsString(settings);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize evaluation settings", e);
        }
    }

    public record RecordedCompletion(String output, Long evaluationId, Double score, long latencyMs, int tokenCount) {}
}
