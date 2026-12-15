package com.progtech.backend.core.domain;

/**
 * Contas do ledger de dupla entrada.
 * Cada conta é um "bucket" onde o dinheiro é registado.
 * O saldo de uma conta = soma dos débitos (positivo) + créditos (negativo).
 *
 * Convenção:
 *  - Débito (amountCents > 0)  → aumenta o saldo da conta
 *  - Crédito (amountCents < 0) → diminui o saldo da conta
 *
 * Exemplo: venda de 1000 MT
 *   Débito  platform:cash               +1000
 *   Crédito seller:payable:42            -850
 *   Crédito platform:commission          -150
 *   → soma = 0 (dupla entrada)
 */
public final class LedgerAccount {

    private LedgerAccount() {}

    public static final String PLATFORM_CASH = "platform:cash";
    public static final String PLATFORM_COMMISSION = "platform:commission";

    public static String sellerPayable(Long sellerId) {
        return "seller:payable:" + sellerId;
    }

    public static String courierPayable(Long courierId) {
        return "courier:payable:" + courierId;
    }

    public static boolean isSellerPayable(String accountId) {
        return accountId != null && accountId.startsWith("seller:payable:");
    }

    public static boolean isCourierPayable(String accountId) {
        return accountId != null && accountId.startsWith("courier:payable:");
    }
}
