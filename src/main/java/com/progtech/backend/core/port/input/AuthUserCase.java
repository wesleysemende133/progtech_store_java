package com.progtech.backend.core.port.input;


import java.time.Instant;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;

public interface AuthUserCase {
    /**
     * AuthUserCaseCommand
     */
    record AuthUserCaseCommand(
                Long id,
                String name,
                String email,
                String passwordHash,
                String phone,
                Role role,
                String adress,
                Instant createdAt,
                Instant updatedAt
            ){}
    
    User createUser(AuthUserCaseCommand command);
}
