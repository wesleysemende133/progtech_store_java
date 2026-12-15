package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.ManageAdminUsersUseCase.AdminUserSummary;
import com.progtech.backend.core.port.input.ManageAdminUsersUseCase.UpdateUserCommand;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManageAdminUsersServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    private ManageAdminUsersService service;

    @BeforeEach
    void setUp() {
        service = new ManageAdminUsersService(userRepository);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private User buildUser(Long id, String name, String email, String phone, String adress,
                           Role role, boolean active) {
        return new User(id, name, email, "hash", phone, role, adress, active,
                Instant.now(), null);
    }

    private User adminUser() {
        return buildUser(1L, "Admin", "admin@x.mz", "+258840000000", "Maputo",
                Role.ROLE_ADMIN, true);
    }

    // ------------------------------------------------------------------
    // listUsers
    // ------------------------------------------------------------------

    @Test
    void listUsers_filtersByQueryAndRole() {
        User a = buildUser(2L, "Ana Silva", "ana@x.mz", null, null, Role.ROLE_SELLER, true);
        User b = buildUser(3L, "Bruno Costa", "bruno@x.mz", null, null, Role.ROLE_CUSTOMER, true);
        User c = buildUser(4L, "Carla Dias", "carla@x.mz", null, null, Role.ROLE_SELLER, true);

        when(userRepository.listAllUsers()).thenReturn(List.of(a, b, c));

        List<AdminUserSummary> result = service.listUsers("silva", Role.ROLE_SELLER);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).id());
        assertEquals("Ana Silva", result.get(0).name());
    }

    // ------------------------------------------------------------------
    // getUserById
    // ------------------------------------------------------------------

    @Test
    void getUserById_returnsSummary() {
        User u = adminUser();
        when(userRepository.findUserById(1L)).thenReturn(Optional.of(u));

        AdminUserSummary summary = service.getUserById(1L);

        assertEquals(1L, summary.id());
        assertEquals("Admin", summary.name());
        assertEquals("admin@x.mz", summary.email());
        assertEquals("+258840000000", summary.phone());
        assertEquals("Maputo", summary.adress());
        assertTrue(summary.active());
        assertEquals(Set.of(Role.ROLE_ADMIN), summary.roles());
    }

    @Test
    void getUserById_throwsWhenNotFound() {
        when(userRepository.findUserById(99L)).thenReturn(Optional.empty());

        DomainException ex = assertThrows(DomainException.class,
                () -> service.getUserById(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    // ------------------------------------------------------------------
    // updateUserRoles
    // ------------------------------------------------------------------

    @Test
    void updateUserRoles_changesRole() {
        User target = buildUser(2L, "Ana", "ana@x.mz", null, null, Role.ROLE_CUSTOMER, true);
        User actor = adminUser();

        when(userRepository.findUserById(2L)).thenReturn(Optional.of(target));
        when(userRepository.findUserByEmail("admin@x.mz")).thenReturn(Optional.of(actor));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserSummary summary = service.updateUserRoles(2L, Set.of(Role.ROLE_SELLER), "admin@x.mz");

        assertEquals(Set.of(Role.ROLE_SELLER), summary.roles());
        assertEquals(Role.ROLE_SELLER, target.getRole());
        verify(userRepository).save(target);
    }

    @Test
    void updateUserRoles_rejectsEmptyRoles() {
        DomainException ex = assertThrows(DomainException.class,
                () -> service.updateUserRoles(2L, Set.of(), "admin@x.mz"));
        assertTrue(ex.getMessage().toLowerCase().contains("role"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserRoles_preventsSelfDemotion() {
        User actor = adminUser();
        when(userRepository.findUserById(1L)).thenReturn(Optional.of(actor));
        when(userRepository.findUserByEmail("admin@x.mz")).thenReturn(Optional.of(actor));

        DomainException ex = assertThrows(DomainException.class,
                () -> service.updateUserRoles(1L, Set.of(Role.ROLE_CUSTOMER), "admin@x.mz"));
        assertTrue(ex.getMessage().toLowerCase().contains("admin"));
        verify(userRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // updateUserStatus
    // ------------------------------------------------------------------

    @Test
    void updateUserStatus_togglesActive() {
        User target = buildUser(2L, "Ana", "ana@x.mz", null, null, Role.ROLE_CUSTOMER, true);
        User actor = adminUser();

        when(userRepository.findUserById(2L)).thenReturn(Optional.of(target));
        when(userRepository.findUserByEmail("admin@x.mz")).thenReturn(Optional.of(actor));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserSummary summary = service.updateUserStatus(2L, false, "admin@x.mz");

        assertFalse(summary.active());
        assertFalse(target.isActive());
        verify(userRepository).save(target);
    }

    @Test
    void updateUserStatus_preventsSelfDeactivation() {
        User actor = adminUser();
        when(userRepository.findUserById(1L)).thenReturn(Optional.of(actor));
        when(userRepository.findUserByEmail("admin@x.mz")).thenReturn(Optional.of(actor));

        DomainException ex = assertThrows(DomainException.class,
                () -> service.updateUserStatus(1L, false, "admin@x.mz"));
        assertTrue(ex.getMessage().toLowerCase().contains("desativar"));
        verify(userRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // updateUser (NOVO)
    // ------------------------------------------------------------------

    @Test
    void updateUser_updatesNamePhoneAdress_keepsEmail() {
        User target = buildUser(2L, "Ana", "ana@x.mz", "+258840000001", "Matola",
                Role.ROLE_CUSTOMER, true);

        when(userRepository.findUserById(2L)).thenReturn(Optional.of(target));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateUserCommand cmd = new UpdateUserCommand(
                "Ana Silva", "+258840000999", "Maputo - Polana");

        AdminUserSummary summary = service.updateUser(2L, cmd, "admin@x.mz");

        assertEquals("Ana Silva", summary.name());
        assertEquals("+258840000999", summary.phone());
        assertEquals("Maputo - Polana", summary.adress());
        assertEquals("ana@x.mz", summary.email(), "email NÃO deve mudar");
        assertNotNull(target.getUpdatedAt());
        verify(userRepository).save(target);
    }

    @Test
    void updateUser_ignoresBlankName_keepsOriginal() {
        User target = buildUser(2L, "Ana", "ana@x.mz", "+258840000001", "Matola",
                Role.ROLE_CUSTOMER, true);

        when(userRepository.findUserById(2L)).thenReturn(Optional.of(target));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateUserCommand cmd = new UpdateUserCommand(
                "   ", "+258840000999", "Maputo");

        AdminUserSummary summary = service.updateUser(2L, cmd, "admin@x.mz");

        assertEquals("Ana", summary.name(), "nome em branco não deve sobrescrever");
        assertEquals("+258840000999", summary.phone());
    }

    @Test
    void updateUser_throwsWhenUserNotFound() {
        when(userRepository.findUserById(99L)).thenReturn(Optional.empty());

        DomainException ex = assertThrows(DomainException.class,
                () -> service.updateUser(99L,
                        new UpdateUserCommand("X", null, null),
                        "admin@x.mz"));
        assertTrue(ex.getMessage().contains("99"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_persistsExactlyTheSameInstance() {
        User target = buildUser(2L, "Ana", "ana@x.mz", null, null, Role.ROLE_CUSTOMER, true);

        when(userRepository.findUserById(2L)).thenReturn(Optional.of(target));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateUser(2L,
                new UpdateUserCommand("Ana 2", "123", "Endereço X"),
                "admin@x.mz");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(2L, captor.getValue().getId());
        assertEquals("Ana 2", captor.getValue().getName());
    }
}
