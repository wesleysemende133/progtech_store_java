package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.enumeration.Role;

import java.util.List;
import java.util.Set;

public interface ManageAdminUsersUseCase {

    record AdminUserSummary(
            Long id,
            String name,
            String email,
            String phone,
            String adress,
            Set<Role> roles,
            boolean active
    ) {}

    /** Nome, telefone e endereço — o email NÃO muda pelo admin. */
    record UpdateUserCommand(
            String name,
            String phone,
            String adress
    ) {}

    List<AdminUserSummary> listUsers(String query, Role roleFilter);

    AdminUserSummary getUserById(Long userId);

    AdminUserSummary updateUserRoles(Long targetUserId, Set<Role> newRoles, String actorEmail);

    AdminUserSummary updateUserStatus(Long targetUserId, boolean active, String actorEmail);

    AdminUserSummary updateUser(Long targetUserId, UpdateUserCommand command, String actorEmail);
}
