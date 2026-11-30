package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.AuthUserCase;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private AuthUserCase.AuthUserCaseCommand validCommand;

    @BeforeEach
    void setUp() {
        validCommand = new AuthUserCase.AuthUserCaseCommand(
                null,
                "Wesley Semende",
                "wesley@progtech.com",
                "senha123",
                "+258841234567",
                Role.ROLE_ADMIN,
                "Maputo",
                null,
                null
        );
    }

    @Test
    @DisplayName("Deve criar um utilizador com sucesso e encriptar a password")
    void shouldCreateUserSuccessfully() {
        // Arrange (Preparação)
        when(passwordEncoder.encode("senha123")).thenReturn("encoded_password_hash");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act (Ação)
        User createdUser = authService.createUser(validCommand);

        // Assert (Verificação)
        assertNotNull(createdUser);
        assertEquals("Wesley Semende", createdUser.getName());
        assertEquals("wesley@progtech.com", createdUser.getEmail());
        assertEquals("encoded_password_hash", createdUser.getPasswordHash());
        assertEquals(Role.ROLE_ADMIN, createdUser.getRole());

        // Garante que o encoder e o repositório foram chamados exatamente uma vez
        verify(passwordEncoder, times(1)).encode("senha123");
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar DomainException ao tentar criar utilizador com nome vazio")
    void shouldThrowExceptionWhenNameIsBlank() {
        // Arrange (Comando com nome inválido/vazio)
        AuthUserCase.AuthUserCaseCommand invalidCommand = new AuthUserCase.AuthUserCaseCommand(
                null,
                "",
                "wesley@progtech.com",
                "senha123",
                "+258841234567",
                Role.ROLE_CUSTOMER,
                "Maputo",
                null,
                null
        );

        // Act & Assert
        DomainException exception = assertThrows(DomainException.class, () -> {
            authService.createUser(invalidCommand);
        });

        assertEquals("O nome não pode ser nulo ou vazio.", exception.getMessage());
        
        // Garante que o repositório NUNCA foi chamado devido à falha na regra de negócio
        verify(userRepositoryPort, never()).save(any(User.class));
    }
}