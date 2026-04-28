package com.infiproton.ai.memory.controller;

import com.infiproton.ai.memory.dto.ChatRequest;
import com.infiproton.ai.memory.dto.ChatResponse;
import com.infiproton.ai.memory.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
class ChatController {

    private final ChatService chatService;

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return chatService.getResponse(request);
    }
}
