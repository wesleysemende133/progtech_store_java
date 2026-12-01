package com.progtech.backend.core.domain;

import java.time.OffsetDateTime;

public class Payment {
    private Long id;
    private Long orderId;
    private Long amountCents; // Ex: 150000 para 1.500,00 MT
    private String currency;  // Sempre "MZN" por defeito
    private String paymentMethod; // "MPESA", "EMOLA", "MKESH", "CARD"
    private String status;        // PENDING, SUCCESS, FAILED
    private String transactionId;
    private OffsetDateTime createdAt;

    // Construtor usado ao criar um novo pagamento no negócio
    public Payment(Long id, Long orderId, Long amountCents, String paymentMethod) {
        this.id = id;
        this.orderId = orderId;
        this.amountCents = amountCents;
        this.currency = "MZN"; // Moeda fixa em Meticais no core
        this.paymentMethod = paymentMethod;
        this.status = "PENDING";
        this.createdAt = OffsetDateTime.now();
    }

    // Construtor completo usado pelo Adaptador JPA para mapear dados da BD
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

   
    public static Payment create(Long orderId, long amountCents, String transactionId, String provider, String status) {
        // Construtor completo de 8 parâmetros: (id, orderId, amountCents, currency, paymentMethod, status, transactionId, createdAt)
        return new Payment(
                null,
                orderId,
                amountCents,
                "MZN",
                provider,
                status,
                transactionId,
                OffsetDateTime.now()
        );
    }

    // Getters
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getAmountCents() { return amountCents; }
    public String getCurrency() { return currency; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public String getTransactionId() { return transactionId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}