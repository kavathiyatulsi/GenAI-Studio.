package com.genaistudio.controller;

import com.genaistudio.dto.SummaryResponse;
import com.genaistudio.service.SummaryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents/summary")
public class SummaryController {
    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @PostMapping("/{id}")
    public SummaryResponse summarize(@PathVariable Long id) {
        return summaryService.summarize(id);
    }
}
