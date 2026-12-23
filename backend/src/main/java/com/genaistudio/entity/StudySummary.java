package com.genaistudio.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "summaries")
public class StudySummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "document_id", nullable = false)
    private Long documentId;
    @Column(nullable = false, columnDefinition = "text")
    private String summaryText;
    @Column(nullable = false, columnDefinition = "text")
    private String keyPoints;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected StudySummary() {}

    public StudySummary(Long documentId, String summaryText, String keyPoints) {
        this.documentId = documentId;
        this.summaryText = summaryText;
        this.keyPoints = keyPoints;
    }

    public Long getId() { return id; }
    public Long getDocumentId() { return documentId; }
    public String getSummaryText() { return summaryText; }
    public String getKeyPoints() { return keyPoints; }
    public Instant getCreatedAt() { return createdAt; }
}
