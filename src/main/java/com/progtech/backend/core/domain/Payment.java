package com.progtech.backend.core.domain;

import java.time.OffsetDateTime;

public class Payment {
    private Long id;
    private Long orderId;
    private Long amountCents;
    private String currency;
    private String paymentMethod;
    private String status;
    private String transactionId;
    private OffsetDateTime createdAt;

    public Payment(Long id, Long orderId, Long amountCents, String paymentMethod) {
        this.id = id;
        this.orderId = orderId;
        this.amountCents = amountCents;
        this.currency = "MZN";
        this.paymentMethod = paymentMethod;
        this.status = "PENDING";
        this.createdAt = OffsetDateTime.now();
    }

    public Payment(Long id, Long orderId, Long amountCents, String currency, String paymentMethod, String status, String transactionId, OffsetDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.amountCents = amountCents;
        this.currency = currency != null ? currency : "MZN";
        this.paymentMethod = paymentMethod;
        this.status = status != null ? status : "PENDING";
        this.transactionId = transactionId;
        this.createdAt = createdAt != null ? createdAt : OffsetDateTime.now();
    }

    public void markAsSuccess(String transactionId) {
        this.status = "SUCCESS";
        this.transactionId = transactionId;
    }

    public void markAsFailed() {
        this.status = "FAILED";
    }

    /**
     * Cria um pagamento PENDING. O transactionId só deve ser definido via markAsSuccess.
     * O parâmetro transactionId é mantido apenas para re-hidratação/adapters,
     * mas o estado inicial é sempre PENDING.
     */
    public static Payment create(Long orderId, long amountCents, String transactionId, String provider, String status) {
        return new Payment(
                null,
                orderId,
                amountCents,
                "MZN",
                provider,
                "PENDING",
                null,
                OffsetDateTime.now()
        );
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getAmountCents() { return amountCents; }
    public String getCurrency() { return currency; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public String getTransactionId() { return transactionId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
