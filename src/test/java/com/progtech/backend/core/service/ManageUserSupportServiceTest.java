package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.SupportTicket;
import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.enumeration.Role;
import com.progtech.backend.core.port.input.ManageUserSupportUseCase.CreateTicketCommand;
import com.progtech.backend.core.port.input.ManageUserSupportUseCase.UserTicketView;
import com.progtech.backend.core.port.output.SupportTicketRepositoryPort;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManageUserSupportServiceTest {

    @Mock
    private SupportTicketRepositoryPort ticketRepository;

    @Mock
    private UserRepositoryPort userRepository;

    private ManageUserSupportService service;

    private User customerUser;
    private User sellerUser;
    private SupportTicket customerTicket;
    private SupportTicket sellerTicket;

    @BeforeEach
    void setUp() {
        service = new ManageUserSupportService(ticketRepository, userRepository);
        Instant now = Instant.parse("2026-12-15T10:00:00Z");

        customerUser = new User(
                10L,
                "Cliente Maputo",
                "cliente@progtech.mz",
                "hash10",
                "841111111",
                Role.ROLE_CUSTOMER,
                "Maputo",
                true,
                now,
                now
        );

        sellerUser = new User(
                20L,
                "Vendedor Matola",
                "vendedor@progtech.mz",
                "hash20",
                "842222222",
                Role.ROLE_SELLER,
                "Matola",
                true,
                now,
                now
        );

        customerTicket = new SupportTicket(
                101L,
                10L,
                "ROLE_CUSTOMER",
                55L,
                "Entrega atrasada",
                "A encomenda ainda não chegou à Matola.",
                Priority.HIGH,
                Status.OPEN,
                null,
                now.minusSeconds(3600),
                null,
                null
        );

        sellerTicket = new SupportTicket(
                202L,
                20L,
                "ROLE_SELLER",
                null,
                "Dúvida sobre repasse",
                "Quando o saldo passa a elegível para repasse?",
                Priority.MEDIUM,
                Status.IN_PROGRESS,
                "Após confirmação de receção (CONFIRMED).",
                now.minusSeconds(1800),
                now,
                null
        );
    }

    @Test
    void shouldCreateTicketForAuthenticatedUserWithDefaultPriority() {
        when(userRepository.findUserByEmail("cliente@progtech.mz")).thenReturn(Optional.of(customerUser));
        when(ticketRepository.save(any(SupportTicket.class))).thenAnswer(invocation -> {
            SupportTicket arg = invocation.getArgument(0);
            arg.setId(303L);
            return arg;
        });

        CreateTicketCommand command = new CreateTicketCommand(
                55L,
                "  Confirmação de entrega  ",
                "  Recebi o pacote hoje mas o botão não atualizou.  ",
                null
        );

        UserTicketView created = service.createTicket("cliente@progtech.mz", command);

        assertEquals(303L, created.id());
        assertEquals(10L, created.requesterId());
        assertEquals("ROLE_CUSTOMER", created.requesterRole());
        assertEquals(55L, created.orderId());
        assertEquals("Confirmação de entrega", created.subject());
        assertEquals("Recebi o pacote hoje mas o botão não atualizou.", created.message());
        assertEquals(Priority.MEDIUM, created.priority());
        assertEquals(Status.OPEN, created.status());
        verify(ticketRepository).save(any(SupportTicket.class));
    }

    @Test
    void shouldListOnlyAuthenticatedUserTickets() {
        when(userRepository.findUserByEmail("cliente@progtech.mz")).thenReturn(Optional.of(customerUser));
        when(ticketRepository.findByRequesterId(10L)).thenReturn(List.of(customerTicket));

        List<UserTicketView> myTickets = service.listMyTickets("cliente@progtech.mz");

        assertEquals(1, myTickets.size());
        assertEquals(101L, myTickets.get(0).id());
        assertEquals(10L, myTickets.get(0).requesterId());
        verify(ticketRepository).findByRequesterId(10L);
        verify(ticketRepository, never()).findAll();
    }

    @Test
    void shouldBlockAccessToTicketBelongingToAnotherUser() {
        when(userRepository.findUserByEmail("cliente@progtech.mz")).thenReturn(Optional.of(customerUser));
        when(ticketRepository.findById(202L)).thenReturn(Optional.of(sellerTicket));

        DomainException ex = assertThrows(
                DomainException.class,
                () -> service.getMyTicketById("cliente@progtech.mz", 202L)
        );

        assertTrue(ex.getMessage().contains("permissão"));
        verify(ticketRepository, never()).save(any());
    }
}