package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.entity.ConversationSummary;
import com.infiproton.ai.memory.repository.ConversationSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EpisodicMemoryService {

    private final EmbeddingModel embeddingModel;
    private final ConversationSummaryRepository repo;
    private final JdbcTemplate jdbcTemplate;

    public void save(UUID conversationId, String userId, String summary) {

        float[] embedding = embeddingModel.embed(summary);

        jdbcTemplate.update("""
            DELETE FROM conversation_summary WHERE conversation_id = ?
            """, conversationId);

        ConversationSummary entity = ConversationSummary.builder()
                .conversationId(conversationId)
                .userId(userId)
                .summary(summary)
                .embedding(embedding)
                .createdAt(LocalDateTime.now())
                .build();
        repo.save(entity);
    }

}
