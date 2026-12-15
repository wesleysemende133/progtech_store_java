package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.LedgerEntry;

import java.util.List;

/**
 * Carteira do sistema (plataforma).
 * Mostra o dinheiro em caixa, comissões, e o que a plataforma deve a sellers/estafetas.
 */
public interface SystemWalletUseCase {

    /** Dinheiro em caixa (platform:cash). */
    long getCashCents();

    /** Comissões acumuladas (platform:commission). */
    long getCommissionCents();

    /** Total devido a sellers (soma de seller:payable:*). */
    long getTotalSellerPayableCents();

    /** Total devido a estafetas (soma de courier:payable:*). */
    long getTotalCourierPayableCents();

    /** Saldo líquido = cash - (seller payable + courier payable). */
    long getNetBalanceCents();

    /** Histórico de movimentos da conta platform:cash. */
    List<LedgerEntry> getCashHistory();

    /** Histórico de movimentos da conta platform:commission. */
    List<LedgerEntry> getCommissionHistory();
}
