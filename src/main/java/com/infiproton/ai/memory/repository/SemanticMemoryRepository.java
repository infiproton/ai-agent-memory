package com.infiproton.ai.memory.repository;

import com.infiproton.ai.memory.entity.SemanticMemory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SemanticMemoryRepository extends JpaRepository<SemanticMemory, UUID> {
}
