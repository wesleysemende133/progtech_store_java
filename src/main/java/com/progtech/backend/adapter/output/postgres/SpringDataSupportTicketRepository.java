package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.SupportTicketJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataSupportTicketRepository extends JpaRepository<SupportTicketJpaEntity, Long> {
    List<SupportTicketJpaEntity> findByRequesterId(Long requesterId);
}