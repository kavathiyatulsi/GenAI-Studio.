package com.genaistudio.controller;

import com.genaistudio.dto.LabRequest;
import com.genaistudio.dto.LabResult;
import com.genaistudio.service.PromptLabService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab")
public class PromptLabController {
    private final PromptLabService promptLabService;

    public PromptLabController(PromptLabService promptLabService) {
        this.promptLabService = promptLabService;
    }

    @PostMapping
    public List<LabResult> run(@Valid @RequestBody LabRequest request) {
        return promptLabService.run(request);
    }
}
