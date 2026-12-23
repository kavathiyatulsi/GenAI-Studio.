package com.genaistudio.controller;

import com.genaistudio.dto.UploadRequest;
import com.genaistudio.entity.Document;
import com.genaistudio.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public Document upload(@Valid @RequestBody UploadRequest request) {
        return documentService.upload(request);
    }

    @GetMapping("/{id}")
    public Document get(@PathVariable Long id) {
        return documentService.get(id);
    }
}
