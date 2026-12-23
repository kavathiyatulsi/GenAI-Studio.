package com.genaistudio.repository;

import com.genaistudio.entity.DocumentChunk;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface ChunkRepository extends CrudRepository<DocumentChunk, Long> {
    List<DocumentChunk> findByDocumentIdOrderByPositionAsc(Long documentId);
}
