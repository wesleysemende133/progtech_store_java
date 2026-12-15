package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.ManageAdminUsersUseCase.AdminUserSummary;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
public class ManageAdminUsersServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    private ManageAdminUsersService service;

    private User adminUser;
    private User sellerUser;
    private User deliveryUser;

    @BeforeEach
    void setUp() {
        service = new ManageAdminUsersService(userRepository);
        Instant now = Instant.parse("2026-12-14T10:00:00Z");

        adminUser = new User(1L, "Wesley Admin", "admin@progtech.mz", "hash1", "840000001", Role.ROLE_ADMIN, "Maputo", true, now, now);
        sellerUser = new User(2L, "Loja Maputo", "loja@progtech.mz", "hash2", "840000002", Role.ROLE_SELLER, "Matola", true, now, now);
        deliveryUser = new User(3L, "Estafeta Rota", "rota@progtech.mz", "hash3", "840000003", Role.ROLE_DELIVERY, "Maputo", false, now, now);
    }

    @Test
    void shouldFilterUsersByQueryAndRole() {
        when(userRepository.listAllUsers()).thenReturn(List.of(adminUser, sellerUser, deliveryUser));

        List<AdminUserSummary> sellers = service.listUsers("loja", Role.ROLE_SELLER);

        assertEquals(1, sellers.size());
        assertEquals(2L, sellers.get(0).id());
        assertEquals(Set.of(Role.ROLE_SELLER), sellers.get(0).roles());
        assertTrue(sellers.get(0).active());
    }

    @Test
    void shouldUpdateTargetUserRole() {
        when(userRepository.findUserById(2L)).thenReturn(Optional.of(sellerUser));
        when(userRepository.findUserByEmail("admin@progtech.mz")).thenReturn(Optional.of(adminUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserSummary updated = service.updateUserRoles(2L, Set.of(Role.ROLE_DELIVERY), "admin@progtech.mz");

        assertEquals(Set.of(Role.ROLE_DELIVERY), updated.roles());
        verify(userRepository).save(sellerUser);
    }

    @Test
    void shouldPreventAdminFromRemovingOwnAdminRole() {
        User secondAdmin = new User(4L, "Outro Admin", "admin2@progtech.mz", "hash4", "840000004", Role.ROLE_ADMIN, "Maputo", true, Instant.now(), null);
        when(userRepository.findUserById(1L)).thenReturn(Optional.of(adminUser));
        when(userRepository.findUserByEmail("admin@progtech.mz")).thenReturn(Optional.of(adminUser));
        lenient().when(userRepository.listAllUsers()).thenReturn(List.of(adminUser, secondAdmin));

        assertThrows(DomainException.class,
                () -> service.updateUserRoles(1L, Set.of(Role.ROLE_CUSTOMER), "admin@progtech.mz"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldPreventDeactivatingOwnAccount() {
        when(userRepository.findUserById(1L)).thenReturn(Optional.of(adminUser));
        when(userRepository.findUserByEmail("admin@progtech.mz")).thenReturn(Optional.of(adminUser));

        assertThrows(DomainException.class,
                () -> service.updateUserStatus(1L, false, "admin@progtech.mz"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldActivateSuspendedUser() {
        when(userRepository.findUserById(3L)).thenReturn(Optional.of(deliveryUser));
        when(userRepository.findUserByEmail("admin@progtech.mz")).thenReturn(Optional.of(adminUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserSummary updated = service.updateUserStatus(3L, true, "admin@progtech.mz");

        assertTrue(updated.active());
        verify(userRepository).save(deliveryUser);
    }
}