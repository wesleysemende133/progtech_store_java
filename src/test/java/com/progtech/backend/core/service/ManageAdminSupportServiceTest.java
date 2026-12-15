package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.SupportTicket;
import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;
import com.progtech.backend.core.port.input.ManageAdminSupportUseCase.SupportTicketView;
import com.progtech.backend.core.port.output.SupportTicketRepositoryPort;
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
class ManageAdminSupportServiceTest {

    @Mock
    private SupportTicketRepositoryPort ticketRepository;

    private ManageAdminSupportService service;

    private SupportTicket openTicket;
    private SupportTicket resolvedTicket;

    @BeforeEach
    void setUp() {
        service = new ManageAdminSupportService(ticketRepository);
        Instant now = Instant.parse("2026-12-14T15:00:00Z");

        openTicket = new SupportTicket(
                1L, 12L, "ROLE_CUSTOMER", 50L,
                "Atraso na entrega na Matola", "Encomenda ainda em trânsito",
                Priority.HIGH, Status.OPEN, null, now, null, null
        );
        resolvedTicket = new SupportTicket(
                2L, 15L, "ROLE_SELLER", null,
                "Dúvida sobre taxa da plataforma", "Como é calculada a comissão?",
                Priority.LOW, Status.RESOLVED, "Taxa aplicada apenas sobre pedidos CONFIRMED.",
                now, now, now
        );
    }

    @Test
    void shouldFilterTicketsByStatusPriorityAndOrderId() {
        when(ticketRepository.findAll()).thenReturn(List.of(openTicket, resolvedTicket));

        List<SupportTicketView> result = service.listTickets(Status.OPEN, Priority.HIGH, 50L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
    }

    @Test
    void shouldMoveTicketToInProgressWhenAdminRepliesOnOpenTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(openTicket));
        when(ticketRepository.save(any(SupportTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        SupportTicketView updated = service.replyAndUpdateTicket(1L, null, "A verificar rota com o estafeta.");

        assertEquals(Status.IN_PROGRESS, updated.status());
        assertEquals("A verificar rota com o estafeta.", updated.adminResponse());
        verify(ticketRepository).save(openTicket);
    }

    @Test
    void shouldRejectEmptyUpdateWithoutStatusOrResponse() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(openTicket));

        assertThrows(DomainException.class, () -> service.replyAndUpdateTicket(1L, null, "   "));
        verify(ticketRepository, never()).save(any());
    }
}