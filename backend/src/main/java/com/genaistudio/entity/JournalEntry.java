package com.genaistudio.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "journal_entries")
public class JournalEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, columnDefinition = "text")
    private String reflection;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected JournalEntry() {}

    public JournalEntry(String reflection) {
        this.reflection = reflection;
    }

    public Long getId() { return id; }
    public String getReflection() { return reflection; }
    public Instant getCreatedAt() { return createdAt; }
}
