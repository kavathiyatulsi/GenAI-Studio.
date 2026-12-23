package com.genaistudio.service;

import com.genaistudio.dto.LabRequest;
import com.genaistudio.dto.LabResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class PromptLabService {
    private final EvalyService evalyService;

    public PromptLabService(EvalyService evalyService) {
        this.evalyService = evalyService;
    }

    public List<LabResult> run(LabRequest request) {
        String role = request.role() == null || request.role().isBlank()
                ? "a helpful assistant" : request.role().trim();
        String tone = request.tone() == null || request.tone().isBlank()
                ? "clear and concise" : request.tone().trim();
        List<CompletableFuture<LabResult>> runs = request.variants().stream()
                .map(variant -> CompletableFuture.supplyAsync(() -> runVariant(request, variant, role, tone)))
                .toList();
        CompletableFuture.allOf(runs.toArray(CompletableFuture[]::new)).join();
        return runs.stream().map(CompletableFuture::join).toList();
    }

    private LabResult runVariant(LabRequest request, String variant, String role, String tone) {
        Map<String, Object> settings = TextGenerationService.settings(request.temperature(), request.maxTokens());
        settings.put("role", role);
        settings.put("tone", tone);
        settings.put("variant", variant);
        String prompt = request.basePrompt().trim() + "\n\nVariant instruction:\n" + variant.trim();
        EvalyService.RecordedCompletion result = evalyService.completeAndRecord(
                "prompt-lab", "You are " + role + ". Respond in a " + tone + " tone.", prompt, settings, request.reference()
        );
        return new LabResult(variant, result.output(), settings, result.score(),
                result.latencyMs(), result.tokenCount(), result.evaluationId());
    }
}
