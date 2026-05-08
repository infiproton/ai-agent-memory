package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.advisors.PersonaAdvisor;
import com.infiproton.ai.memory.advisors.SemanticFactAdvisor;
import com.infiproton.ai.memory.advisors.SummaryAdvisor;
import com.infiproton.ai.memory.dto.ChatRequest;
import com.infiproton.ai.memory.dto.ChatResponse;
import com.infiproton.ai.memory.entity.ChatMessage;
import com.infiproton.ai.memory.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final ConversationService conversationService;
    private final ChatMessageRepository chatMessageRepository;

    private final PersonaExtractionService personaExtractionService;
    private final PersonaService personaService;
    private final PersonaAdvisor personaAdvisor;

    private final SummaryExtractionService summaryExtractionService;
    private final EpisodicMemoryService episodicMemoryService;
    private final SummaryAdvisor summaryAdvisor;

    private final SemanticExtractionService semanticExtractionService;
    private final SemanticMemoryService semanticMemoryService;
    private final SemanticFactAdvisor semanticFactAdvisor;

    public ChatResponse getResponse(ChatRequest chatRequest) {

        UUID conversationId = chatRequest.getConversationId();
        String userId = "john.doe";

        // 1. create conversation if needed
        if (conversationId == null) {
            conversationId = conversationService.createConversation(userId);
        }

        // 2. save user message
        saveChatMessage(conversationId, "USER", chatRequest.getMessage());

        // 3. fetch last N messages
        List<ChatMessage> lastMessages = fetchRecentMessages(conversationId);

        // 4. build prompt
        List<Message> promptMessages = new ArrayList<>();
        for (ChatMessage msg : lastMessages) {
            if ("USER".equals(msg.getRole())) {
                promptMessages.add(new UserMessage(msg.getContent()));
            } else {
                promptMessages.add(new AssistantMessage(msg.getContent()));
            }
        }
        Prompt inputPrompt = new Prompt(promptMessages);

        // 5. call LLM
        String aiResponse = chatClient.prompt(inputPrompt)
                .advisors(advisor -> advisor.param("userId", userId))
                .advisors(personaAdvisor, summaryAdvisor, semanticFactAdvisor)
                .call()
                .content();

        // 6. save assistant message
        saveChatMessage(conversationId, "ASSISTANT", aiResponse);

        // 7. update memory
        updateMemory(userId, conversationId);

        return new ChatResponse(conversationId, aiResponse);
    }

    private void updateMemory(String userId, UUID conversationId) {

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

    private List<ChatMessage> fetchRecentMessages(UUID conversationId){
        List<ChatMessage> allMessages =
                chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);

        return allMessages.stream()
                .skip(Math.max(0, allMessages.size() - 4))
                .toList();
    }

    private void saveChatMessage(UUID conversationId, String role, String content) {
        ChatMessage userMsg = new ChatMessage();
        userMsg.setId(UUID.randomUUID());
        userMsg.setConversationId(conversationId);
        userMsg.setRole(role);
        userMsg.setContent(content);
        userMsg.setCreatedAt(LocalDateTime.now());

        chatMessageRepository.save(userMsg);
    }
}
