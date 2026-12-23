package com.genaistudio.service;

import com.genaistudio.dto.ChatRequest;
import com.genaistudio.dto.ChatResponse;
import com.genaistudio.entity.ChatMessage;
import com.genaistudio.entity.Document;
import com.genaistudio.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {
    private final DocumentService documentService;
    private final ChatMessageRepository messages;
    private final EvalyService evalyService;

    public ChatService(DocumentService documentService, ChatMessageRepository messages, EvalyService evalyService) {
        this.documentService = documentService;
        this.messages = messages;
        this.evalyService = evalyService;
    }

    @Transactional
    public ChatResponse ask(Long documentId, ChatRequest request) {
        Document document = documentService.get(documentId);
        String prompt = "DOCUMENT CONTEXT (the only allowed source):\n"
                + document.getContent() + "\n\nQUESTION:\n" + request.question().trim();
        EvalyService.RecordedCompletion result = evalyService.completeAndRecord(
                "document-chat",
                "Answer the question using ONLY the supplied document context. If the answer is not present, say that the document does not provide enough information. Do not use outside knowledge.",
                prompt,
                TextGenerationService.settings(0.2, 700),
                null
        );
        messages.save(new ChatMessage(documentId, "user", request.question().trim()));
        messages.save(new ChatMessage(documentId, "assistant", result.output()));
        return new ChatResponse(result.output(), result.evaluationId(), result.latencyMs(), result.tokenCount());
    }

    public List<ChatMessage> history(Long documentId) {
        documentService.get(documentId);
        return messages.findByDocumentIdOrderByCreatedAtAsc(documentId);
    }
}
