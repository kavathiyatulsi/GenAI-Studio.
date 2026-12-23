package com.genaistudio.service;

import com.genaistudio.dto.UploadRequest;
import com.genaistudio.entity.Document;
import com.genaistudio.entity.DocumentChunk;
import com.genaistudio.repository.ChunkRepository;
import com.genaistudio.repository.DocumentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentService {
    private static final int CHUNK_SIZE = 900;
    private static final int CHUNK_OVERLAP = 120;
    private final DocumentRepository documents;
    private final ChunkRepository chunks;

    public DocumentService(DocumentRepository documents, ChunkRepository chunks) {
        this.documents = documents;
        this.chunks = chunks;
    }

    @Transactional
    public Document upload(UploadRequest request) {
        Document document = documents.save(new Document(request.title().trim(), request.content().trim()));
        chunks.saveAll(splitIntoChunks(document.getId(), document.getContent()));
        return document;
    }

    public Document get(Long id) {
        return documents.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
    }

    private List<DocumentChunk> splitIntoChunks(Long documentId, String content) {
        List<DocumentChunk> result = new ArrayList<>();
        int start = 0;
        int position = 0;
        while (start < content.length()) {
            int end = Math.min(start + CHUNK_SIZE, content.length());
            if (end < content.length()) {
                int boundary = content.lastIndexOf(' ', end);
                if (boundary > start + CHUNK_SIZE / 2) end = boundary;
            }
            String text = content.substring(start, end).trim();
            if (!text.isEmpty()) result.add(new DocumentChunk(documentId, text, position++));
            if (end == content.length()) break;
            start = Math.max(start + 1, end - CHUNK_OVERLAP);
        }
        return result;
    }
}
