package com.genaistudio.controller;

import com.genaistudio.dto.ChatRequest;
import com.genaistudio.dto.ChatResponse;
import com.genaistudio.entity.ChatMessage;
import com.genaistudio.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{id}")
    public ChatResponse ask(@PathVariable Long id, @Valid @RequestBody ChatRequest request) {
        return chatService.ask(id, request);
    }

    @GetMapping("/{id}")
    public List<ChatMessage> history(@PathVariable Long id) {
        return chatService.history(id);
    }
}
