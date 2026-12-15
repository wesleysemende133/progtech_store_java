package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.ManageAdminUsersUseCase;
import com.progtech.backend.core.port.input.ManageAdminUsersUseCase.AdminUserSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final ManageAdminUsersUseCase manageAdminUsersUseCase;

    public AdminUserController(ManageAdminUsersUseCase manageAdminUsersUseCase) {
        this.manageAdminUsersUseCase = manageAdminUsersUseCase;
    }

    public record UpdateRolesRequest(Set<String> roles) {}
    public record UpdateStatusRequest(boolean active) {}
    /** Nome, telefone e endereço — o email NÃO muda pelo admin. */
    public record UpdateUserRequest(String name, String phone, String adress) {}

    @GetMapping
    public ResponseEntity<List<AdminUserSummary>> listUsers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role
    ) {
        Role parsedRole = (role != null && !role.isBlank()) ? Role.fromValue(role) : null;
        return ResponseEntity.ok(manageAdminUsersUseCase.listUsers(q, parsedRole));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminUserSummary> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(manageAdminUsersUseCase.getUserById(id));
    }

    @PatchMapping("/{id}/roles")
    public ResponseEntity<AdminUserSummary> updateUserRoles(
            @PathVariable Long id,
            @RequestBody UpdateRolesRequest request,
            Authentication authentication
    ) {
        Set<Role> parsedRoles = (request == null || request.roles() == null)
                ? Set.of()
                : request.roles().stream()
                        .filter(r -> r != null && !r.isBlank())
                        .map(Role::fromValue)
                        .collect(Collectors.toSet());

        return ResponseEntity.ok(
                manageAdminUsersUseCase.updateUserRoles(id, parsedRoles, authentication.getName())
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminUserSummary> updateUserStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request,
            Authentication authentication
    ) {
        boolean active = request != null && request.active();
        return ResponseEntity.ok(
                manageAdminUsersUseCase.updateUserStatus(id, active, authentication.getName())
        );
    }

    /** NOVO — atualiza nome, telefone e endereço (email não muda). */
    @PatchMapping("/{id}")
    public ResponseEntity<AdminUserSummary> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request,
            Authentication authentication
    ) {
        var command = new ManageAdminUsersUseCase.UpdateUserCommand(
                request.name(),
                request.phone(),
                request.adress()
        );
        return ResponseEntity.ok(
                manageAdminUsersUseCase.updateUser(id, command, authentication.getName())
        );
    }

    @ExceptionHandler({DomainException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> handleDomainError(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}
