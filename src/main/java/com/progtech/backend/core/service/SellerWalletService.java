package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.input.SellerWalletUseCase;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SellerWalletService implements SellerWalletUseCase {

    private final LedgerUseCase ledgerUseCase;

    public SellerWalletService(LedgerUseCase ledgerUseCase) {
        this.ledgerUseCase = ledgerUseCase;
    }

    @Override
    public long getAvailableCents(Long sellerId) {
        return ledgerUseCase.getSellerPayableCents(sellerId);
    }

    @Override
    public List<LedgerEntry> getHistory(Long sellerId) {
        return ledgerUseCase.getAccountHistory(LedgerAccount.sellerPayable(sellerId));
    }
}
