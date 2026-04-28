package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.entity.Conversation;
import com.infiproton.ai.memory.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class ConversationService {

    private final ConversationRepository repo;

    public UUID createConversation(String userId) {
        Conversation conversation =  new Conversation(UUID.randomUUID(),
                userId,
                LocalDateTime.now());

        repo.save(conversation);
        return conversation.getId();
    }
}
