package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.LedgerEntry;

import java.util.List;
import java.util.Optional;

public interface LedgerRepositoryPort {

    LedgerEntry save(LedgerEntry entry);

    Optional<LedgerEntry> findById(Long id);

    List<LedgerEntry> findAll();

    /** Todas as entries de uma conta (para calcular saldo e histórico). */
    List<LedgerEntry> findByAccountId(String accountId);

    /** Saldo de uma conta = soma dos amountCents (positivo = débito, negativo = crédito). */
    long getBalanceCents(String accountId);

    /** Entries de uma conta, ordenadas por data descendente (mais recente primeiro). */
    List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(String accountId);
}
