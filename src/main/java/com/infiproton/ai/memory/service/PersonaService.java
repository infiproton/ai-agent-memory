package com.infiproton.ai.memory.service;

import com.infiproton.ai.memory.entity.UserPersona;
import com.infiproton.ai.memory.repository.UserPersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonaService {
    private final UserPersonaRepository repo;

    public Map<String, String> get(String userId) {

        return repo.findByUserId(userId).stream()
                .collect(Collectors.toMap(
                        UserPersona::getKey,
                        UserPersona::getValue
                ));
    }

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
