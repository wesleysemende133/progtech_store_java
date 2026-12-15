package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.SupportTicketJpaEntity;
import com.progtech.backend.core.domain.SupportTicket;
import com.progtech.backend.core.port.output.SupportTicketRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SupportTicketRepositoryAdapter implements SupportTicketRepositoryPort {

    private final SpringDataSupportTicketRepository repository;

    public SupportTicketRepositoryAdapter(SpringDataSupportTicketRepository repository) {
        this.repository = repository;
    }

    @Override
    public SupportTicket save(SupportTicket ticket) {
        SupportTicketJpaEntity entity = toJpaEntity(ticket);
        SupportTicketJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<SupportTicket> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<SupportTicket> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<SupportTicket> findByRequesterId(Long requesterId) {
        return repository.findByRequesterId(requesterId).stream()
                .map(this::toDomain)
                .toList();
    }

    private SupportTicketJpaEntity toJpaEntity(SupportTicket ticket) {
        return new SupportTicketJpaEntity(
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

    private SupportTicket toDomain(SupportTicketJpaEntity entity) {
        return new SupportTicket(
                entity.getId(),
                entity.getRequesterId(),
                entity.getRequesterRole(),
                entity.getOrderId(),
                entity.getSubject(),
                entity.getMessage(),
                entity.getPriority(),
                entity.getStatus(),
                entity.getAdminResponse(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getResolvedAt()
        );
    }
}