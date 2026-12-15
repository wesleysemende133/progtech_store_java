package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.ManageAdminUsersUseCase;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ManageAdminUsersService implements ManageAdminUsersUseCase {

    private final UserRepositoryPort userRepository;

    public ManageAdminUsersService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<AdminUserSummary> listUsers(String query, Role roleFilter) {
        String normalizedQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";

        return userRepository.listAllUsers().stream()
                .filter(user -> matchesQuery(user, normalizedQuery))
                .filter(user -> matchesRole(user, roleFilter))
                .map(this::toSummary)
                .toList();
    }

    @Override
    public AdminUserSummary getUserById(Long userId) {
        return toSummary(findUserOrThrow(userId));
    }

    @Override
    public AdminUserSummary updateUserRoles(Long targetUserId, Set<Role> newRoles, String actorEmail) {
        if (newRoles == null || newRoles.isEmpty()) {
            throw new DomainException("O utilizador deve possuir uma role válida.");
        }

        Role targetRole = newRoles.iterator().next();
        User targetUser = findUserOrThrow(targetUserId);
        User actorUser = userRepository.findUserByEmail(actorEmail)
                .orElseThrow(() -> new DomainException("Utilizador administrador não encontrado."));

        if (targetUser.getId().equals(actorUser.getId()) && targetRole != Role.ROLE_ADMIN) {
            throw new DomainException("Não é permitido remover a role ADMIN da sua própria conta.");
        }

        boolean losingAdmin = targetUser.getRole() == Role.ROLE_ADMIN && targetRole != Role.ROLE_ADMIN;
        if (losingAdmin && countActiveAdmins() <= 1) {
            throw new DomainException("O sistema deve manter pelo menos um administrador ativo.");
        }

        targetUser.updateRole(targetRole);
        User saved = userRepository.save(targetUser);
        return toSummary(saved);
    }

    @Override
    public AdminUserSummary updateUserStatus(Long targetUserId, boolean active, String actorEmail) {
        User targetUser = findUserOrThrow(targetUserId);
        User actorUser = userRepository.findUserByEmail(actorEmail)
                .orElseThrow(() -> new DomainException("Utilizador administrador não encontrado."));

        if (!active && targetUser.getId().equals(actorUser.getId())) {
            throw new DomainException("Não é permitido desativar a sua própria conta.");
        }

        if (!active && targetUser.getRole() == Role.ROLE_ADMIN && targetUser.isActive() && countActiveAdmins() <= 1) {
            throw new DomainException("Não é permitido desativar o último administrador ativo.");
        }

        targetUser.updateStatus(active);
        User saved = userRepository.save(targetUser);
        return toSummary(saved);
    }

    /**
     * Atualiza nome, telefone e endereço do utilizador.
     * Usa o método updateProfile que JÁ EXISTE no domínio User — sem duplicação.
     * O email NÃO é alterado (é o login).
     */
    @Override
    @Transactional
    public AdminUserSummary updateUser(Long targetUserId, UpdateUserCommand command, String actorEmail) {
        User targetUser = findUserOrThrow(targetUserId);

        targetUser.updateProfile(command.name(), command.phone(), command.adress());
        User saved = userRepository.save(targetUser);

        return toSummary(saved);
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findUserById(userId)
                .orElseThrow(() -> new DomainException("Utilizador não encontrado: " + userId));
    }

    private long countActiveAdmins() {
        return userRepository.listAllUsers().stream()
                .filter(User::isActive)
                .filter(u -> u.getRole() == Role.ROLE_ADMIN)
                .count();
    }

    private boolean matchesQuery(User user, String q) {
        if (q.isEmpty()) {
            return true;
        }
        return (user.getName() != null && user.getName().toLowerCase(Locale.ROOT).contains(q))
                || (user.getEmail() != null && user.getEmail().toLowerCase(Locale.ROOT).contains(q));
    }

    private boolean matchesRole(User user, Role roleFilter) {
        if (roleFilter == null) {
            return true;
        }
        return user.getRole() == roleFilter;
    }

    private AdminUserSummary toSummary(User user) {
        Set<Role> roles = user.getRole() != null ? Set.of(user.getRole()) : Set.of();
        return new AdminUserSummary(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getAdress(),
                roles,
                user.isActive()
        );
    }
}
