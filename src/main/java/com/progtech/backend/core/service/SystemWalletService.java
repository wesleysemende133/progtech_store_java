package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.input.SystemWalletUseCase;
import com.progtech.backend.core.port.output.LedgerRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemWalletService implements SystemWalletUseCase {

    private final LedgerUseCase ledgerUseCase;
    private final LedgerRepositoryPort ledgerRepository;

    public SystemWalletService(LedgerUseCase ledgerUseCase,
                               LedgerRepositoryPort ledgerRepository) {
        this.ledgerUseCase = ledgerUseCase;
        this.ledgerRepository = ledgerRepository;
    }

    @Override
    public long getCashCents() {
        return ledgerUseCase.getBalanceCents(LedgerAccount.PLATFORM_CASH);
    }

    @Override
    public long getCommissionCents() {
        return ledgerUseCase.getBalanceCents(LedgerAccount.PLATFORM_COMMISSION);
    }

    @Override
    public long getTotalSellerPayableCents() {
        // Soma de todas as contas seller:payable:*
        return ledgerRepository.findAll().stream()
                .filter(e -> LedgerAccount.isSellerPayable(e.getAccountId()))
                .mapToLong(LedgerEntry::getAmountCents)
                .sum();
    }

    @Override
    public long getTotalCourierPayableCents() {
        // Soma de todas as contas courier:payable:*
        return ledgerRepository.findAll().stream()
                .filter(e -> LedgerAccount.isCourierPayable(e.getAccountId()))
                .mapToLong(LedgerEntry::getAmountCents)
                .sum();
    }

    @Override
    public long getNetBalanceCents() {
        // O saldo líquido é: cash - (o que a plataforma deve a sellers + estafetas)
        // Nota: o cash já inclui o dinheiro que entrou (vendas + payouts).
        // O payable já está negativo (crédito), por isso somamos (payable é negativo).
        // Ex.: cash = 1000, seller payable = -850 (crédito), courier payable = -100 (crédito)
        //   → net = 1000 + (-850) + (-100) = 50 (a plataforma fica com 50)
        // Mas o "getTotalSellerPayableCents" devolve -850 (soma dos créditos).
        // Para o net, fazemos: cash - (valor absoluto do payable) = 1000 - 850 - 100 = 50.
        long sellerPayable = getTotalSellerPayableCents();   // -850
        long courierPayable = getTotalCourierPayableCents(); // -100
        // Como payable é negativo (crédito), o valor absoluto é o que a plataforma deve:
        return getCashCents() + sellerPayable + courierPayable;
    }

    @Override
    public List<LedgerEntry> getCashHistory() {
        return ledgerUseCase.getAccountHistory(LedgerAccount.PLATFORM_CASH);
    }

    @Override
    public List<LedgerEntry> getCommissionHistory() {
        return ledgerUseCase.getAccountHistory(LedgerAccount.PLATFORM_COMMISSION);
    }
}
