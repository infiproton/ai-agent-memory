package com.infiproton.ai.memory.advisors;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

@Component
public class FinalPromptAdvisor implements CallAdvisor  {

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain callAdvisorChain) {


        String persona = (String) request.context().getOrDefault("persona", "");
        String semantic = (String) request.context().getOrDefault("semantic", "");
        String episodic = (String) request.context().getOrDefault("episodic", "");

        StringBuilder system = new StringBuilder();

        if (!persona.isBlank()) {
            system.append("""
                You MUST follow these user profile constraints:
                """).append(persona).append("\n\n");
        }

        if (!semantic.isBlank()) {
            system.append("""
                User preferences learned over time:
                """).append(semantic).append("\n\n");
        }

        if (!episodic.isBlank()) {
            system.append("""
                Relevant past experiences:
                """).append(episodic).append("\n\n");
        }

        system.append("""
            Use the above context when generating your response.
            Be consistent with user preferences.
        """);

        System.out.println("===== FINAL PROMPT =====");
        System.out.println(system);
        System.out.println("========================");

        Prompt newPrompt = request.prompt().augmentSystemMessage(system.toString());
        ChatClientRequest newRequest = request.mutate()
                .prompt(newPrompt)
                .build();

        return callAdvisorChain.nextCall(newRequest);
    }

    @Override
    public String getName() {
        return "final-prompt-advisor";
    }

    @Override
    public int getOrder() {
        return 999;
    }
}
