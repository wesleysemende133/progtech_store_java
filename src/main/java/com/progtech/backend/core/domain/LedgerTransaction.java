package com.progtech.backend.core.domain;

import java.time.Instant;
import java.util.List;

/**
 * Uma transação do ledger = 2+ LedgerEntry que somam ZERO (dupla entrada).
 * Ex.: venda de 1000 MT → 3 entries (cash +1000, seller -850, commission -150).
 */
public class LedgerTransaction {

    private final String description;
    private final Long orderId;
    private final Instant createdAt;
    private final List<LedgerEntry> entries;

    public LedgerTransaction(String description, Long orderId, List<LedgerEntry> entries) {
        if (description == null || description.isBlank()) {
            throw new DomainException("Descrição é obrigatória.");
        }
        if (entries == null || entries.size() < 2) {
            throw new DomainException("Uma transação precisa de pelo menos 2 entries.");
        }
        long sum = entries.stream().mapToLong(LedgerEntry::getAmountCents).sum();
        if (sum != 0) {
            throw new DomainException("Dupla entrada violada: soma = " + sum + " (deve ser 0).");
        }
        this.description = description;
        this.orderId = orderId;
        this.createdAt = Instant.now();
        this.entries = entries;
    }

    public String getDescription() { return description; }
    public Long getOrderId() { return orderId; }
    public Instant getCreatedAt() { return createdAt; }
    public List<LedgerEntry> getEntries() { return entries; }
}
