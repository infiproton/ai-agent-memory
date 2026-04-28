package com.infiproton.ai.memory.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class ChatRequest {
    private UUID conversationId;
    private String message;
}
