package com.infiproton.ai.memory.advisors;

import com.infiproton.ai.memory.service.SemanticMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SemanticFactAdvisor implements CallAdvisor {

    private final SemanticMemoryService semanticService;
    private final EmbeddingModel embeddingModel;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain callAdvisorChain) {

        String userId = (String) request.context().get("userId");
        String query = request.prompt().getUserMessage().getText();

        float[] queryEmbedding = embeddingModel.embed(query);

        List<String> facts = semanticService.findRelevantFacts(userId, queryEmbedding);
        if (facts.isEmpty()) {
            return callAdvisorChain.nextCall(request);
        }

        String semanticText = String.join("\n", facts);

        String currentSystemMessage = request.prompt().getSystemMessage().getText();

        Prompt newPrompt = request.prompt().augmentSystemMessage(currentSystemMessage + """
            
            ---
            User preferences learned over time:
            """ + semanticText);

        ChatClientRequest newRequest = request.mutate()
                .prompt(newPrompt)
                .build();

        newPrompt.getSystemMessages().forEach(m -> {
            System.out.println("[" + m.getMessageType() + "]");
            System.out.println(m.getText());
            System.out.println("----------------------------------");
        });

        return callAdvisorChain.nextCall(newRequest);
    }

    @Override
    public String getName() {
        return "semantic-advisor";
    }

    @Override
    public int getOrder() {
        return 2;
    }
}
