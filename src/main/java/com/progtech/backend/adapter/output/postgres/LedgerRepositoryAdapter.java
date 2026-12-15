package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.LedgerEntryJpaEntity;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.port.output.LedgerRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class LedgerRepositoryAdapter implements LedgerRepositoryPort {

    private final SpringDataLedgerEntryRepository repository;

    public LedgerRepositoryAdapter(SpringDataLedgerEntryRepository repository) {
        this.repository = repository;
    }

    @Override
    public LedgerEntry save(LedgerEntry entry) {
        return toDomain(repository.save(toJpa(entry)));
    }

    @Override
    public Optional<LedgerEntry> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<LedgerEntry> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<LedgerEntry> findByAccountId(String accountId) {
        return repository.findByAccountId(accountId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(String accountId) {
        return repository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public long getBalanceCents(String accountId) {
        return repository.sumAmountByAccountId(accountId);
    }

    private LedgerEntryJpaEntity toJpa(LedgerEntry e) {
        return new LedgerEntryJpaEntity(
                e.getId(), e.getAccountId(), e.getAmountCents(),
                e.getDescription(), e.getOrderId(), e.getCreatedAt()
        );
    }

    private LedgerEntry toDomain(LedgerEntryJpaEntity e) {
        return new LedgerEntry(
                e.getId(), e.getAccountId(), e.getAmountCents(),
                e.getDescription(), e.getOrderId(), e.getCreatedAt()
        );
    }
}
