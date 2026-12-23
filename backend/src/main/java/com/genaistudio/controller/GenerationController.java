package com.genaistudio.controller;

import com.genaistudio.dto.GenerationRequest;
import com.genaistudio.dto.GenerationResponse;
import com.genaistudio.service.TextGenerationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/generate")
public class GenerationController {
    private final TextGenerationService generationService;

    public GenerationController(TextGenerationService generationService) {
        this.generationService = generationService;
    }

    @PostMapping
    public GenerationResponse generate(@Valid @RequestBody GenerationRequest request) {
        return generationService.generate(request);
    }
}
