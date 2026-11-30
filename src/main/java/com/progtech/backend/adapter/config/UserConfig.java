package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.UserRepositoryPort;
import com.progtech.backend.core.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserConfig {

    @Bean
    public AuthService authService(UserRepositoryPort userRepositoryPort, PasswordEncoder passwordEncoder) {
        return new AuthService(userRepositoryPort, passwordEncoder);
    }
}