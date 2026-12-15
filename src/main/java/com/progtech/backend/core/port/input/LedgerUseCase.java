package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.domain.LedgerTransaction;

import java.util.List;

public interface LedgerUseCase {

    /** Regista uma transação de dupla entrada (2+ entries que somam zero). */
    LedgerTransaction recordTransaction(LedgerTransaction transaction);

    /** Saldo de uma conta. */
    long getBalanceCents(String accountId);

    /** Histórico de uma conta (mais recente primeiro). */
    List<LedgerEntry> getAccountHistory(String accountId);

    /** Saldo do vendedor (quanto a plataforma lhe deve). */
    long getSellerPayableCents(Long sellerId);

    /** Saldo do estafeta (quanto a plataforma lhe deve). */
    long getCourierPayableCents(Long courierId);

    /** Payout: debita payable, credita cash. */
    LedgerTransaction recordPayout(String accountId, long amountCents, String description);
}
