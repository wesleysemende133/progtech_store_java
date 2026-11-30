package com.progtech.backend.core.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.AuthUserCase;
import com.progtech.backend.core.port.output.UserRepositoryPort;

public class AuthService implements AuthUserCase {
    
    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepositoryPort userRepositoryPort, PasswordEncoder passwordEncoder) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createUser(AuthUserCaseCommand command) {
        // Encripta a palavra-passe antes de criar a entidade de domínio
        String encodedPassword = passwordEncoder.encode(command.passwordHash());

        User user = new User(
            null, // ID gerado pela base de dados
            command.name(),
            command.email(),
            encodedPassword,
            command.phone(),
            command.role(),
            command.adress(),
            Instant.now(),
            null
        );

        return userRepositoryPort.save(user);
    }

    public List<User> listAllUsers() {
        return userRepositoryPort.listAllUsers();
    }

    public Optional<User> findUserById(Long id) {
        return userRepositoryPort.findUserById(id);
    }

    public Optional<User> findUserByEmail(String email) {
        return userRepositoryPort.findUserByEmail(email);
    }

    public User updateProfile(Long id, String name, String phone, String adress) {
        User user = userRepositoryPort.findUserById(id)
                .orElseThrow(() -> new DomainException("Utilizador não encontrado com o ID: " + id));

        // Altera o estado utilizando o método de negócio da própria entidade
        user.updateProfile(name, phone, adress);

        return userRepositoryPort.save(user);
    }

    public User updateRole(Long id, Role role) {
        User user = userRepositoryPort.findUserById(id)
                .orElseThrow(() -> new DomainException("Utilizador não encontrado com o ID: " + id));

        user.updateRole(role);

        return userRepositoryPort.save(user);
    }
}