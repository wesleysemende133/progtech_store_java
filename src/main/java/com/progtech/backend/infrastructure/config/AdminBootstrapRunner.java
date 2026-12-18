package com.progtech.backend.infrastructure.config;

import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.service.AuthService;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.bootstrap-admin", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final AuthService authService;

    public AdminBootstrapRunner(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        List<User> users = authService.listAllUsers();
        int promoted = 0;

        for (User user : users) {
            String email = user.getEmail() == null ? "" : user.getEmail().toLowerCase(Locale.ROOT);
            String name = user.getName() == null ? "" : user.getName().toLowerCase(Locale.ROOT);

            if (email.contains("wesley") || name.contains("wesley")) {
                if (user.getRole() != Role.ROLE_ADMIN) {
                    authService.updateRole(user.getId(), Role.ROLE_ADMIN);
                    promoted++;
                    log.info("Promovido para ROLE_ADMIN: id={}, email={}", user.getId(), user.getEmail());
                }
            }
        }

        log.info("Bootstrap temporário concluído. Total promovidos: {}", promoted);
    }
}
