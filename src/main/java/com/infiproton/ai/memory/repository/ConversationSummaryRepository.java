package com.infiproton.ai.memory.repository;

import com.infiproton.ai.memory.entity.ConversationSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConversationSummaryRepository extends JpaRepository<ConversationSummary, UUID> {
}
