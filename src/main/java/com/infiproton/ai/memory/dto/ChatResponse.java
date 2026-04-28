package com.infiproton.ai.memory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class ChatResponse {
    private UUID conversationId;
    private String response;
}
