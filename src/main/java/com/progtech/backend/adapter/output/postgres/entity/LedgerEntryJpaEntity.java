package com.progtech.backend.adapter.output.postgres.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ledger_entries", indexes = {
        @Index(name = "idx_ledger_account_id", columnList = "account_id"),
        @Index(name = "idx_ledger_created_at", columnList = "created_at")
})
public class LedgerEntryJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "amount_cents", nullable = false)
    private long amountCents;

    @Column(nullable = false)
    private String description;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public LedgerEntryJpaEntity() {}

    public LedgerEntryJpaEntity(Long id, String accountId, long amountCents,
                                String description, Long orderId, Instant createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.amountCents = amountCents;
        this.description = description;
        this.orderId = orderId;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getAccountId() { return accountId; }
    public long getAmountCents() { return amountCents; }
    public String getDescription() { return description; }
    public Long getOrderId() { return orderId; }
    public Instant getCreatedAt() { return createdAt; }
}
