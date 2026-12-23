package com.genaistudio.repository;

import com.genaistudio.entity.ChatMessage;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface ChatMessageRepository extends CrudRepository<ChatMessage, Long> {
    List<ChatMessage> findByDocumentIdOrderByCreatedAtAsc(Long documentId);
}
