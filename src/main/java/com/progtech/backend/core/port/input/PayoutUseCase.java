package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.LedgerTransaction;

public interface PayoutUseCase {

    /**
     * Regista um payout (levantamento):
     *   Débito  payable:{account}    +amount
     *   Crédito platform:cash         -amount
     *
     * @param accountId a conta a debitar (ex.: "seller:payable:42", "courier:payable:7")
     * @param amountCents valor (deve ser > 0 e <= saldo)
     * @param description descrição (ex.: "Payout seller #42")
     */
    LedgerTransaction payout(String accountId, long amountCents, String description);
}
