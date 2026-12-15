package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.SupportTicket;
import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.ManageUserSupportUseCase;
import com.progtech.backend.core.port.output.SupportTicketRepositoryPort;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class ManageUserSupportService implements ManageUserSupportUseCase {

    private final SupportTicketRepositoryPort ticketRepository;
    private final UserRepositoryPort userRepository;

    public ManageUserSupportService(
            SupportTicketRepositoryPort ticketRepository,
            UserRepositoryPort userRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @Override
    public UserTicketView createTicket(String requesterIdentifier, CreateTicketCommand command) {
        User requester = resolveUser(requesterIdentifier);

        if (command == null || command.subject() == null || command.subject().isBlank()) {
            throw new DomainException("O assunto do ticket é obrigatório.");
        }
        if (command.message() == null || command.message().isBlank()) {
            throw new DomainException("A mensagem do ticket é obrigatória.");
        }

        Priority priority = command.priority() != null ? command.priority() : Priority.MEDIUM;
        Instant now = Instant.now();

        SupportTicket ticket = new SupportTicket(
                null,
                requester.getId(),
                requester.getRole() != null ? requester.getRole().name() : "ROLE_CUSTOMER",
                command.orderId(),
                command.subject().trim(),
                command.message().trim(),
                priority,
                Status.OPEN,
                null,
                now,
                null,
                null
        );

        SupportTicket saved = ticketRepository.save(ticket);
        return toView(saved);
    }

    @Override
    public List<UserTicketView> listMyTickets(String requesterIdentifier) {
        User requester = resolveUser(requesterIdentifier);

        return ticketRepository.findByRequesterId(requester.getId()).stream()
                .sorted(Comparator.comparing(SupportTicket::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toView)
                .toList();
    }

    @Override
    public UserTicketView getMyTicketById(String requesterIdentifier, Long ticketId) {
        User requester = resolveUser(requesterIdentifier);

        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new DomainException("Ticket de suporte não encontrado: " + ticketId));

        if (!requester.getId().equals(ticket.getRequesterId())) {
            throw new DomainException("Não tens permissão para consultar este ticket.");
        }

        return toView(ticket);
    }

    private User resolveUser(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new DomainException("Utilizador não autenticado.");
        }
        return userRepository.findUserByEmail(identifier)
                .orElseThrow(() -> new DomainException("Utilizador não encontrado para o identificador: " + identifier));
    }

    private UserTicketView toView(SupportTicket ticket) {
        return new UserTicketView(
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