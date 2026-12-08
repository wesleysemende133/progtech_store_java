package com.progtech.backend.core.port.input;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;

public interface AuthUserCase {
    
    record AuthUserCaseCommand(
                Long id,
                String name,
                String email,
                @JsonProperty("password") String passwordHash,
                String phone,
                Role role,
                String adress,
                Instant createdAt,
                Instant updatedAt
    ){}
    
    User createUser(AuthUserCaseCommand command);
}
