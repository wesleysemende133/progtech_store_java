package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.LedgerEntry;

import java.util.List;

public interface SellerWalletUseCase {

    /** Saldo disponível do vendedor (quanto a plataforma lhe deve). */
    long getAvailableCents(Long sellerId);

    /** Histórico de ganhos do vendedor (entries em seller:payable:{sellerId}). */
    List<LedgerEntry> getHistory(Long sellerId);
}
