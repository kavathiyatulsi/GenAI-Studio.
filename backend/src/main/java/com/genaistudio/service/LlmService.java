package com.genaistudio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class LlmService {
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${llm.provider:ollama}")
    private String provider;
    @Value("${ollama.api.url}")
    private String ollamaUrl;
    @Value("${ollama.api.model}")
    private String ollamaModel;
    @Value("${openai.api.url}")
    private String openAiUrl;
    @Value("${openai.api.model}")
    private String openAiModel;
    @Value("${openai.api.key:}")
    private String openAiKey;

    public LlmService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public String complete(String systemPrompt, String userPrompt, Map<String, Object> settings) {
        String selectedProvider = provider.trim().toLowerCase(Locale.ROOT);
        if ("ollama".equals(selectedProvider)) {
            return completeWithOllama(systemPrompt, userPrompt, settings);
        }
        if ("openai".equals(selectedProvider)) {
            return completeWithOpenAi(systemPrompt, userPrompt, settings);
        }
        throw new IllegalStateException("Unsupported llm.provider: " + provider);
    }

    private String completeWithOllama(String systemPrompt, String userPrompt, Map<String, Object> settings) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", ollamaModel);
        body.put("stream", false);
        body.put("messages", messages(systemPrompt, userPrompt));
        body.put("options", options(settings));

        JsonNode response = restTemplate.postForObject(ollamaUrl, new HttpEntity<>(body, jsonHeaders()), JsonNode.class);
        JsonNode content = response == null ? null : response.path("message").path("content");
        return requireGeneratedText(content, "Ollama");
    }

    private String completeWithOpenAi(String systemPrompt, String userPrompt, Map<String, Object> settings) {
        if (openAiKey == null || openAiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is required when llm.provider=openai");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", openAiModel);
        body.put("messages", messages(systemPrompt, userPrompt));
        body.put("temperature", settings.getOrDefault("temperature", 0.7));
        body.put("max_tokens", settings.getOrDefault("maxTokens", 512));

        HttpHeaders headers = jsonHeaders();
        headers.setBearerAuth(openAiKey);
        JsonNode response = restTemplate.postForObject(openAiUrl, new HttpEntity<>(body, headers), JsonNode.class);
        JsonNode content = response == null ? null : response.path("choices").path(0).path("message").path("content");
        return requireGeneratedText(content, "OpenAI-compatible provider");
    }

    private List<Map<String, String>> messages(String systemPrompt, String userPrompt) {
        return List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        );
    }

    private Map<String, Object> options(Map<String, Object> settings) {
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("temperature", settings.getOrDefault("temperature", 0.7));
        options.put("num_predict", settings.getOrDefault("maxTokens", 512));
        return options;
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private String requireGeneratedText(JsonNode content, String providerName) {
        if (content == null || !content.isTextual() || content.asText().isBlank()) {
            throw new IllegalStateException(providerName + " returned no generated text");
        }
        return content.asText();
    }
}
