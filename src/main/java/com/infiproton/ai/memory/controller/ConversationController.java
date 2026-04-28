package com.infiproton.ai.memory.controller;

import com.infiproton.ai.memory.dto.MessageDto;
import com.infiproton.ai.memory.entity.Conversation;
import com.infiproton.ai.memory.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
class ConversationController {

    private final ConversationService conversationService;

    @GetMapping("/conversations")
    public List<Conversation> getConversations() {
        String userId = "john.doe";
        return conversationService.getConversations(userId);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public List<MessageDto> getMessages(@PathVariable UUID conversationId) {
        return conversationService.getMessages(conversationId);
    }



}
