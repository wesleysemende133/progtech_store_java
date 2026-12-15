package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.enumeration.Role;

import java.util.List;
import java.util.Set;

public interface ManageAdminUsersUseCase {

    record AdminUserSummary(
            Long id,
            String name,
            String email,
            Set<Role> roles,
            boolean active
    ) {}

    List<AdminUserSummary> listUsers(String query, Role roleFilter);

    AdminUserSummary getUserById(Long userId);

    AdminUserSummary updateUserRoles(Long targetUserId, Set<Role> newRoles, String actorEmail);

    AdminUserSummary updateUserStatus(Long targetUserId, boolean active, String actorEmail);
}