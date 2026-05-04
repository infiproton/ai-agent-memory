package com.infiproton.ai.memory.repository;

import com.infiproton.ai.memory.entity.UserPersona;
import com.infiproton.ai.memory.entity.UserPersonaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserPersonaRepository extends JpaRepository<UserPersona, UserPersonaId> {

    List<UserPersona> findByUserId(String userId);
}
