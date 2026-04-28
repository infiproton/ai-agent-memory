package com.infiproton.ai.memory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ChatMessage {
    @Id
    private UUID id;

    private UUID conversationId;

    private String role; // USER / ASSISTANT

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;
}
