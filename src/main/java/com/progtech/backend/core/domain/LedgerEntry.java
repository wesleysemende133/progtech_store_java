package com.progtech.backend.core.domain;

import java.time.Instant;

/**
 * Uma entrada no ledger (livro-razão) de dupla entrada.
 *
 * Cada operação financeira (venda, payout, comissão) cria 2+ LedgerEntry
 * cuja soma de amountCents é ZERO (débito = crédito).
 *
 * - amountCents > 0 → débito (aumenta o saldo da conta)
 * - amountCents < 0 → crédito (diminui o saldo da conta)
 */
public class LedgerEntry {

    private Long id;
    private String accountId;      // ex.: "platform:cash", "seller:payable:42"
    private long amountCents;      // + débito / - crédito
    private String description;    // ex.: "Venda #100", "Payout #5"
    private Long orderId;          // opcional — liga à encomenda
    private Instant createdAt;

    public LedgerEntry(Long id, String accountId, long amountCents,
                       String description, Long orderId, Instant createdAt) {
        if (accountId == null || accountId.isBlank()) {
            throw new DomainException("AccountId é obrigatório.");
        }
        if (amountCents == 0) {
            throw new DomainException("Amount não pode ser zero.");
        }
        if (description == null || description.isBlank()) {
            throw new DomainException("Descrição é obrigatória.");
        }
        this.id = id;
        this.accountId = accountId;
        this.amountCents = amountCents;
        this.description = description;
        this.orderId = orderId;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public Long getId() { return id; }
    public String getAccountId() { return accountId; }
    public long getAmountCents() { return amountCents; }
    public String getDescription() { return description; }
    public Long getOrderId() { return orderId; }
    public Instant getCreatedAt() { return createdAt; }

    public boolean isDebit() { return amountCents > 0; }
    public boolean isCredit() { return amountCents < 0; }
}
