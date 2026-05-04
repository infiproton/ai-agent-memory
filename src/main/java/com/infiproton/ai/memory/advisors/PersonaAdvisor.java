package com.infiproton.ai.memory.advisors;

import com.infiproton.ai.memory.service.PersonaService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PersonaAdvisor implements CallAdvisor {

    private final PersonaService personaService;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain callAdvisorChain) {

        String userId = (String) request.context().get("userId");

        if (userId == null) {
            return callAdvisorChain.nextCall(request);
        }

        Map<String, String> persona = personaService.get(userId);
        if (persona.isEmpty()) {
            return callAdvisorChain.nextCall(request);
        }

        String personaText = persona.entrySet().stream()
                .map(e -> "- " + e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));

        String currentSystemMessage = request.prompt().getSystemMessage().getText();

        Prompt newPrompt = request.prompt().augmentSystemMessage(currentSystemMessage + """
                
                ---
                You MUST follow these user preferences:
                """ + personaText);

        ChatClientRequest newRequest = request.mutate().prompt(newPrompt).build();

        newPrompt.getSystemMessages().forEach(m -> {
            System.out.println("[" + m.getMessageType() + "]");
            System.out.println(m.getText());
            System.out.println("----------------------------------");
        });

        return callAdvisorChain.nextCall(newRequest);
    }

    @Override
    public String getName() {
        return "persona-advisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
