package com.genaistudio.service;

import com.genaistudio.dto.ChatRequest;
import com.genaistudio.dto.RagResponse;
import com.genaistudio.entity.DocumentChunk;
import com.genaistudio.repository.ChunkRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class RagService {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]{3,}");
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "are", "was", "were", "with", "that", "this", "from",
            "what", "when", "where", "which", "who", "how", "why", "does", "can", "could",
            "about", "into", "your", "their", "them", "have", "has", "had", "not"
    );
    private final DocumentService documentService;
    private final ChunkRepository chunks;
    private final EvalyService evalyService;

    public RagService(DocumentService documentService, ChunkRepository chunks, EvalyService evalyService) {
        this.documentService = documentService;
        this.chunks = chunks;
        this.evalyService = evalyService;
    }

    public RagResponse ask(Long documentId, ChatRequest request) {
        documentService.get(documentId);
        Set<String> queryTerms = terms(request.question());
        List<ScoredChunk> selected = chunks.findByDocumentIdOrderByPositionAsc(documentId).stream()
                .map(chunk -> new ScoredChunk(chunk, overlap(queryTerms, terms(chunk.getChunkText()))))
                .filter(item -> item.score() > 0)
                .sorted(Comparator.comparingInt(ScoredChunk::score).reversed()
                        .thenComparingInt(item -> item.chunk().getPosition()))
                .limit(4)
                .toList();

        if (selected.isEmpty()) {
            return new RagResponse(
                    "I couldn't find relevant passages in this document to answer that question.",
                    List.of(), false, "Low — no matching evidence was retrieved", null
            );
        }

        String evidence = selected.stream()
                .map(item -> "[Chunk " + (item.chunk().getPosition() + 1) + "]\n" + item.chunk().getChunkText())
                .reduce((left, right) -> left + "\n\n" + right)
                .orElseThrow();
        String prompt = "Retrieved evidence (use only these passages):\n" + evidence
                + "\n\nQuestion:\n" + request.question().trim()
                + "\n\nIf the evidence does not answer the question, say so. Cite chunk numbers in your answer.";
        Map<String, Object> settings = TextGenerationService.settings(0.1, 700);
        settings.put("retrieval", "keyword-overlap");
        settings.put("retrievedChunkCount", selected.size());
        EvalyService.RecordedCompletion result = evalyService.completeAndRecord(
                "rag", "Answer ONLY from the retrieved evidence. Do not add facts from prior knowledge.", prompt, settings, null
        );

        List<RagResponse.UsedChunk> usedChunks = selected.stream()
                .map(item -> new RagResponse.UsedChunk(
                        item.chunk().getPosition() + 1, item.chunk().getChunkText(), item.score()
                ))
                .toList();
        String confidence = selected.get(0).score() >= 3
                ? "Moderate — multiple query terms matched"
                : "Low — only limited query terms matched";
        return new RagResponse(result.output(), usedChunks, true, confidence, result.evaluationId());
    }

    private Set<String> terms(String text) {
        Set<String> result = new HashSet<>();
        var matcher = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String word = matcher.group();
            if (!STOP_WORDS.contains(word)) result.add(word);
        }
        return result;
    }

    private int overlap(Set<String> query, Set<String> chunk) {
        return (int) query.stream().filter(chunk::contains).count();
    }

    private record ScoredChunk(DocumentChunk chunk, int score) {}
}
