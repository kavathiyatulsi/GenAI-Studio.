package com.genaistudio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "document_chunks", indexes = @Index(name = "idx_chunk_doc", columnList = "document_id"))
public class DocumentChunk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "document_id", nullable = false)
    private Long documentId;
    @Column(name = "chunk_text", nullable = false, columnDefinition = "text")
    private String chunkText;
    @Column(nullable = false)
    private int position;

    protected DocumentChunk() {}

    public DocumentChunk(Long documentId, String chunkText, int position) {
        this.documentId = documentId;
        this.chunkText = chunkText;
        this.position = position;
    }

    public Long getId() { return id; }
    public Long getDocumentId() { return documentId; }
    public String getChunkText() { return chunkText; }
    public int getPosition() { return position; }
}
