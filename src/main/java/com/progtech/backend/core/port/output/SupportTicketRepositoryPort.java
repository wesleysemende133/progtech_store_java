package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.SupportTicket;
import java.util.List;
import java.util.Optional;

public interface SupportTicketRepositoryPort {
    SupportTicket save(SupportTicket ticket);
    Optional<SupportTicket> findById(Long id);
    List<SupportTicket> findAll();
    List<SupportTicket> findByRequesterId(Long requesterId);
}