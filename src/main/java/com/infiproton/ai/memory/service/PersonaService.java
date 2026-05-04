package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.entity.UserPersona;
import com.infiproton.ai.memory.repository.UserPersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PersonaService {
    private final UserPersonaRepository repo;

    public void save(String userId, Map<String, String> data) {

        data.forEach((key, value) -> {
            UserPersona p = UserPersona.builder()
                    .userId(userId)
                    .key(key)
                    .value(value)
                    .updatedAt(LocalDateTime.now())
                    .build();
            repo.save(p);
        });
    }

}
