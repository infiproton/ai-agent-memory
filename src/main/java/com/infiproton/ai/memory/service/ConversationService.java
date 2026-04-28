package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.dto.MessageDto;
import com.infiproton.ai.memory.entity.Conversation;
import com.infiproton.ai.memory.repository.ChatMessageRepository;
import com.infiproton.ai.memory.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository repo;
    private final ChatMessageRepository  chatMessageRepository;

    public List<Conversation> getConversations(String userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<MessageDto> getMessages(UUID conversationId) {
        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(m -> new MessageDto(m.getRole(), m.getContent()))
                .toList();
    }

    public UUID createConversation(String userId) {
        Conversation conversation =  new Conversation(UUID.randomUUID(),
                userId,
                LocalDateTime.now());

        repo.save(conversation);
        return conversation.getId();
    }
}
