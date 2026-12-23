package com.genaistudio.service;

import com.genaistudio.dto.JournalRequest;
import com.genaistudio.entity.JournalEntry;
import com.genaistudio.repository.JournalEntryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JournalService {
    private final JournalEntryRepository repository;

    public JournalService(JournalEntryRepository repository) {
        this.repository = repository;
    }

    public JournalEntry save(JournalRequest request) {
        return repository.save(new JournalEntry(request.reflection().trim()));
    }

    public List<JournalEntry> list() {
        return repository.findAllByOrderByCreatedAtDesc();
    }
}
