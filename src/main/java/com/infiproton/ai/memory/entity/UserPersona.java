package com.infiproton.ai.memory.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_persona")
@IdClass(UserPersonaId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPersona {

    @Id
    private String userId;

    @Id
    private String key;

    private String value;

    private LocalDateTime updatedAt;
}
