package com.progtech.backend.core.domain;

import java.time.Instant;

public class Delivery {
    private Long id;
    private Long orderId;
    private String deliveryAddress;
    private long shippingFeeCents;
    private String status; // PENDING, DISPATCHED, DELIVERED, CANCELLED
    private Instant updatedAt;

    public Delivery(Long id, Long orderId, String deliveryAddress, long shippingFeeCents, String status, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.deliveryAddress = deliveryAddress;
        this.shippingFeeCents = shippingFeeCents;
        this.status = status != null ? status : "PENDING";
        this.updatedAt = updatedAt != null ? updatedAt : Instant.now();
        validate();
    }

    public void validate() {
        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new DomainException("O endereço de entrega não pode estar vazio.");
        }
        if (shippingFeeCents < 0) {
            throw new DomainException("A taxa de entrega não pode ser negativa.");
        }
    }

    public void dispatch() {
        if (!"PENDING".equals(this.status)) {
            throw new DomainException("Apenas entregas pendentes podem ser despachadas.");
        }
        this.status = "DISPATCHED";
        this.updatedAt = Instant.now();
    }

    public void deliver() {
        if (!"DISPATCHED".equals(this.status)) {
            throw new DomainException("Apenas entregas despachadas podem ser marcadas como entregues.");
        }
        this.status = "DELIVERED";
        this.updatedAt = Instant.now();
    }

    public void updateStatus(String newStatus) {
        if ("DELIVERED".equals(newStatus) && !"DISPATCHED".equals(this.status)) {
            throw new DomainException("Apenas entregas despachadas podem ser marcadas como entregues.");
        }
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    // Getters
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public long getShippingFeeCents() { return shippingFeeCents; }
    public String getStatus() { return status; }
    public Instant getUpdatedAt() { return updatedAt; }
}