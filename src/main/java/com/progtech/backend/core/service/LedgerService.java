package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.domain.WalletBalance;
import com.progtech.backend.core.domain.LedgerTransaction;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.output.LedgerRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LedgerService implements LedgerUseCase {

    private final LedgerRepositoryPort ledgerRepository;

    public LedgerService(LedgerRepositoryPort ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
    }

    @Override
    @Transactional
    public LedgerTransaction recordTransaction(LedgerTransaction transaction) {
        // Valida dupla entrada (já é validado no construtor do LedgerTransaction)
        for (LedgerEntry entry : transaction.getEntries()) {
            ledgerRepository.save(entry);
        }
        return transaction;
    }

    @Override
    public long getBalanceCents(String accountId) {
        return ledgerRepository.getBalanceCents(accountId);
    }

    @Override
    public List<LedgerEntry> getAccountHistory(String accountId) {
        return ledgerRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    @Override
    public long getSellerPayableCents(Long sellerId) {
        return ledgerRepository.getBalanceCents(LedgerAccount.sellerPayable(sellerId));
    }

    @Override
    public long getCourierPayableCents(Long courierId) {
        return ledgerRepository.getBalanceCents(LedgerAccount.courierPayable(courierId));
    }

    @Override
    @Transactional
    public LedgerTransaction recordPayout(String accountId, long amountCents, String description) {
        long rawBalance = ledgerRepository.getBalanceCents(accountId);
        WalletBalance walletBalance = (LedgerAccount.isSellerPayable(accountId) || LedgerAccount.isCourierPayable(accountId))
                ? WalletBalance.fromPayableLedgerCents(rawBalance)
                : WalletBalance.fromPositiveLedgerCents(rawBalance);
        walletBalance.validateWithdrawal(amountCents);

        // Débito payable (-amount) + crédito cash (+amount) → soma 0? NÃO — invertido!
        // Payout: o payable diminui (débito no payable? depende da convenção).
        // Convenção: payable tem saldo POSITIVO (crédito -850 → saldo +850).
        // Payout: débito payable (aumenta? não — credita payable = -850, mas queremos -850 no saldo).
        //
        // Simplificação: o payable é um PASSIVO (a plataforma DEVE ao vendedor).
        // Saldo positivo em payable = a plataforma deve.
        // Payout: DEBITAR payable (reduz o que a plataforma deve) + CREDITAR cash (sai dinheiro).
        // → payable.amountCents = +amount (débito), cash.amountCents = -amount (crédito).
        // Soma = 0 ✅.
        LedgerEntry debitPayable = new LedgerEntry(
                null, accountId, amountCents,
                description + " (payout)", null, null);
        LedgerEntry creditCash = new LedgerEntry(
                null, LedgerAccount.PLATFORM_CASH, -amountCents,
                description + " (payout)", null, null);

        LedgerTransaction tx = new LedgerTransaction(description, null, List.of(debitPayable, creditCash));
        return recordTransaction(tx);
    }
}
