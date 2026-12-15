package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;
import java.time.Instant;
import java.util.List;

public interface ManageAdminSupportUseCase {

    record SupportTicketView(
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

    List<SupportTicketView> listTickets(Status statusFilter, Priority priorityFilter, Long orderId);

    SupportTicketView getTicketById(Long ticketId);

    SupportTicketView replyAndUpdateTicket(Long ticketId, Status nextStatus, String adminResponse);
}