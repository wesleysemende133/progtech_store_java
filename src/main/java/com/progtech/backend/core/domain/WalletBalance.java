package com.progtech.backend.core.domain;

public final class WalletBalance {

    private final long rawLedgerCents;
    private final long availableToWithdrawCents;

    private WalletBalance(long rawLedgerCents, long availableToWithdrawCents) {
        this.rawLedgerCents = rawLedgerCents;
        this.availableToWithdrawCents = Math.max(0L, availableToWithdrawCents);
    }

    public static WalletBalance fromPayableLedgerCents(long rawLedgerCents) {
        long receivableCents = rawLedgerCents < 0 ? -rawLedgerCents : 0L;
        return new WalletBalance(rawLedgerCents, receivableCents);
    }

    public static WalletBalance fromPositiveLedgerCents(long rawLedgerCents) {
        return new WalletBalance(rawLedgerCents, Math.max(0L, rawLedgerCents));
    }

    public void validateWithdrawal(long amountCents) {
        if (amountCents <= 0) {
            throw new DomainException("O valor de levantamento deve ser maior que zero.");
        }
        if (availableToWithdrawCents <= 0) {
            throw new DomainException("Não existe saldo disponível para levantamento.");
        }
        if (amountCents > availableToWithdrawCents) {
            throw new DomainException(
                    "Saldo disponível insuficiente (" + availableToWithdrawCents
                            + " cêntimos) para levantar " + amountCents + " cêntimos."
            );
        }
    }

    public long getRawLedgerCents() {
        return rawLedgerCents;
    }

    public long getAvailableToWithdrawCents() {
        return availableToWithdrawCents;
    }

    public boolean canWithdraw() {
        return availableToWithdrawCents > 0;
    }
}
