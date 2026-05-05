package com.infiproton.ai.memory.advisors;

import com.infiproton.ai.memory.entity.ConversationSummary;
import com.infiproton.ai.memory.service.EpisodicMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SummaryAdvisor implements CallAdvisor {
    private final EmbeddingModel embeddingModel;
    private final EpisodicMemoryService episodicService;


    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

        String userId = (String) chatClientRequest.context().get("userId");

        String query = chatClientRequest.prompt().getUserMessage().getText();
        float[] queryEmbedding = embeddingModel.embed(query);

        List<ConversationSummary> summaries = episodicService.findSimilar(userId, queryEmbedding);

        if (summaries.isEmpty()) {
            return callAdvisorChain.nextCall(chatClientRequest);
        }

        String summaryText = summaries.stream()
                .map(ConversationSummary::getSummary)
                .collect(Collectors.joining("\n"));

        String currentSystemMessage = chatClientRequest.prompt().getSystemMessage().getText();

        Prompt newPrompt = chatClientRequest.prompt().augmentSystemMessage(currentSystemMessage + """
                
                ---
                Relevant past conversations:
                """ + summaryText);

        ChatClientRequest newRequest = chatClientRequest.mutate().prompt(newPrompt).build();

        newPrompt.getSystemMessages().forEach(m -> {
            System.out.println("[" + m.getMessageType() + "]");
            System.out.println(m.getText());
            System.out.println("----------------------------------");
        });

        return callAdvisorChain.nextCall(newRequest);
    }

    @Override
    public String getName() {
        return "summary-advisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
