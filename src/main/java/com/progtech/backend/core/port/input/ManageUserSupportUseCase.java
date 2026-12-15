package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;

import java.time.Instant;
import java.util.List;

public interface ManageUserSupportUseCase {

    record CreateTicketCommand(
            Long orderId,
            String subject,
            String message,
            Priority priority
    ) {}

    record UserTicketView(
            Long id,
            Long requesterId,
            String requesterRole,
            Long orderId,
            String subject,
            String message,
            Priority priority,
            Status status,
            String adminResponse,
            Instant createdAt,
            Instant updatedAt,
            Instant resolvedAt
    ) {}

    UserTicketView createTicket(String requesterIdentifier, CreateTicketCommand command);

    List<UserTicketView> listMyTickets(String requesterIdentifier);

    UserTicketView getMyTicketById(String requesterIdentifier, Long ticketId);
}