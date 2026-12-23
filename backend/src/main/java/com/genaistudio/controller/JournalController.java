package com.genaistudio.controller;

import com.genaistudio.dto.JournalRequest;
import com.genaistudio.entity.JournalEntry;
import com.genaistudio.service.JournalService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/journal")
public class JournalController {
    private final JournalService journalService;

    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    @PostMapping
    public JournalEntry save(@Valid @RequestBody JournalRequest request) {
        return journalService.save(request);
    }

    @GetMapping
    public List<JournalEntry> list() {
        return journalService.list();
    }
}
