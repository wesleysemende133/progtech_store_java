package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.SupportTicket;
import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;
import com.progtech.backend.core.port.input.ManageAdminSupportUseCase;
import com.progtech.backend.core.port.output.SupportTicketRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManageAdminSupportService implements ManageAdminSupportUseCase {

    private final SupportTicketRepositoryPort ticketRepository;

    public ManageAdminSupportService(SupportTicketRepositoryPort ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public List<SupportTicketView> listTickets(Status statusFilter, Priority priorityFilter, Long orderId) {
        return ticketRepository.findAll().stream()
                .filter(t -> statusFilter == null || statusFilter == t.getStatus())
                .filter(t -> priorityFilter == null || priorityFilter == t.getPriority())
                .filter(t -> orderId == null || (orderId.equals(t.getOrderId())))
                .map(this::toView)
                .toList();
    }

    @Override
    public SupportTicketView getTicketById(Long ticketId) {
        SupportTicket ticket = findTicketOrThrow(ticketId);
        return toView(ticket);
    }

    @Override
    public SupportTicketView replyAndUpdateTicket(Long ticketId, Status nextStatus, String adminResponse) {
        SupportTicket ticket = findTicketOrThrow(ticketId);
        if (nextStatus == null && (adminResponse == null || adminResponse.isBlank())) {
            throw new DomainException("Informe um novo estado ou uma resposta para atualizar o ticket.");
        }
        ticket.updateByAdmin(nextStatus, adminResponse);
        SupportTicket saved = ticketRepository.save(ticket);
        return toView(saved);
    }

    private SupportTicket findTicketOrThrow(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new DomainException("Ticket de suporte não encontrado: " + ticketId));
    }

    private SupportTicketView toView(SupportTicket ticket) {
        return new SupportTicketView(
                ticket.getId(),
                ticket.getRequesterId(),
                ticket.getRequesterRole(),
                ticket.getOrderId(),
                ticket.getSubject(),
                ticket.getMessage(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getAdminResponse(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt()
        );
    }
}