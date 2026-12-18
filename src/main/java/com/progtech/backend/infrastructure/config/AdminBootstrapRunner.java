package com.progtech.backend.infrastructure.config;

import java.time.Instant;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.AuthUserCase.AuthUserCaseCommand;
import com.progtech.backend.core.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.bootstrap-admin", name = "enabled", havingValue = "true")
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final AuthService authService;

    @Value("${app.bootstrap-admin.email:}")
    private String email;

    @Value("${app.bootstrap-admin.password:}")
    private String password;

    @Value("${app.bootstrap-admin.name:Administrador}")
    private String name;

    @Value("${app.bootstrap-admin.phone:}")
    private String phone;

    @Value("${app.bootstrap-admin.address:Maputo}")
    private String address;

    public AdminBootstrapRunner(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        if (email == null || email.isBlank()) {
            log.warn("Bootstrap admin ignorado: APP_BOOTSTRAP_ADMIN_EMAIL não definido.");
            return;
        }

        String safePhone = (phone == null || phone.isBlank()) ? "000000000" : phone.trim();
String safeAddress = (address == null || address.isBlank()) ? "Maputo" : address.trim();

authService.findUserByEmail(normalizedEmail).ifPresentOrElse(
    existing -> {
        authService.updateProfile(existing.getId(), name, safePhone, safeAddress);
        if (existing.getRole() != Role.ROLE_ADMIN) {
            authService.updateRole(existing.getId(), Role.ROLE_ADMIN);
            log.info("Utilizador {} promovido a ROLE_ADMIN.", normalizedEmail);
        } else {
            log.info("Utilizador {} já possui ROLE_ADMIN.", normalizedEmail);
        }
    },
    () -> {
        if (password == null || password.isBlank()) {
            log.warn("Bootstrap admin ignorado para {}: APP_BOOTSTRAP_ADMIN_PASSWORD não definido.", normalizedEmail);
            return;
        }

        AuthUserCaseCommand command = new AuthUserCaseCommand(
            null,
            name,
            normalizedEmail,
            password,
            safePhone,
            Role.ROLE_ADMIN,
            safeAddress,
            Instant.now(),
            null
        );

        User created = authService.createUser(command);
        if (created.getRole() != Role.ROLE_ADMIN && created.getId() != null) {
            authService.updateRole(created.getId(), Role.ROLE_ADMIN);
        }
        log.info("Admin criado com sucesso (id={}, email={}).", created.getId(), created.getEmail());
    }
);
    }
}
