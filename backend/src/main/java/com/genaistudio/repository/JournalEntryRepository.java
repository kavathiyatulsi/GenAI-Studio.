package com.genaistudio.repository;

import com.genaistudio.entity.JournalEntry;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface JournalEntryRepository extends CrudRepository<JournalEntry, Long> {
    List<JournalEntry> findAllByOrderByCreatedAtDesc();
}
