package com.genaistudio.controller;

import com.genaistudio.dto.ChatRequest;
import com.genaistudio.dto.RagResponse;
import com.genaistudio.service.RagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rag")
public class RagController {
    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/{id}")
    public RagResponse ask(@PathVariable Long id, @Valid @RequestBody ChatRequest request) {
        return ragService.ask(id, request);
    }
}
