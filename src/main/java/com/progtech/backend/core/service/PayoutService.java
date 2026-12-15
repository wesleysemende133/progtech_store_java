package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.domain.LedgerTransaction;
import com.progtech.backend.core.domain.WalletBalance;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.input.PayoutUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PayoutService implements PayoutUseCase {

    private final LedgerUseCase ledgerUseCase;

    public PayoutService(LedgerUseCase ledgerUseCase) {
        this.ledgerUseCase = ledgerUseCase;
    }

    @Override
    @Transactional
    public LedgerTransaction payout(String accountId, long amountCents, String description) {
        if (amountCents <= 0) {
            throw new DomainException("Valor do payout deve ser positivo.");
        }
        if (!LedgerAccount.isSellerPayable(accountId) && !LedgerAccount.isCourierPayable(accountId)) {
            throw new DomainException("Conta inválida para payout: " + accountId);
        }

        long rawBalance = ledgerUseCase.getBalanceCents(accountId);
        WalletBalance walletBalance = WalletBalance.fromPayableLedgerCents(rawBalance);
        walletBalance.validateWithdrawal(amountCents);

        // Débito payable (+amount) + crédito cash (-amount) = soma 0 ✅
        LedgerEntry debitPayable = new LedgerEntry(
                null, accountId, amountCents,
                description, null, null);
        LedgerEntry creditCash = new LedgerEntry(
                null, LedgerAccount.PLATFORM_CASH, -amountCents,
                description, null, null);

        LedgerTransaction tx = new LedgerTransaction(description, null, List.of(debitPayable, creditCash));
        return ledgerUseCase.recordTransaction(tx);
    }
}
