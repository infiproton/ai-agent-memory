package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.dto.ChatCompletedEvent;
import com.infiproton.ai.memory.entity.ChatMessage;
import com.infiproton.ai.memory.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class MemoryWorker {
    private final ChatMessageRepository chatMessageRepository;

    private final PersonaExtractionService personaExtractionService;
    private final PersonaService personaService;

    private final SummaryExtractionService summaryExtractionService;
    private final EpisodicMemoryService episodicMemoryService;

    private final SemanticExtractionService semanticExtractionService;
    private final SemanticMemoryService semanticMemoryService;

    @Async
    @EventListener
    public void handle(ChatCompletedEvent event) {

        UUID conversationId = event.getConversationId();
        String userId = event.getUserId();

        List<ChatMessage> allMessages =
                chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);

        if(!allMessages.isEmpty()) {
            List<ChatMessage> userMessages = allMessages.stream()
                    .filter(m -> "USER".equals(m.getRole()))
                    .toList();

            Map<String, String> personaData = personaExtractionService.extract(userMessages);
            personaService.save(userId, personaData);

            String conversationSummary = summaryExtractionService.summarize(allMessages);
            episodicMemoryService.save(conversationId, userId, conversationSummary);

            List<String> facts = semanticExtractionService.extractFacts(userMessages);
            semanticMemoryService.save(userId, facts);
        }
    }
}
