package com.rishabh.cryptopulse.controller;

import com.rishabh.cryptopulse.chat.ChatService;
import com.rishabh.cryptopulse.dto.ChatRequest;
import com.rishabh.cryptopulse.dto.ChatResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String reply = chatService.chat(request.message());
        return new ChatResponse(reply, request.conversationId());
    }
}
