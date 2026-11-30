package com.progtech.backend.core.domain;

import java.time.OffsetDateTime;
import java.util.List;

public class Order {
    private Long id;
    private Long customerId;
    private List<OrderItem> items;
    private Long totalAmountCents;
    private String currency; // "MZN"
    private String status;   // PENDING, PAID, CANCELLED, SHIPPED
    private String deliveryAddress;
    private OffsetDateTime createdAt;

    public Order(Long id, Long customerId, List<OrderItem> items, String deliveryAddress) {
        this.id = id;
        this.customerId = customerId;
        this.items = items;
        this.currency = "MZN";
        this.status = "PENDING";
        this.deliveryAddress = deliveryAddress;
        this.createdAt = OffsetDateTime.now();
        this.totalAmountCents = calculateTotal();
    }

    private Long calculateTotal() {
        if (items == null || items.isEmpty()) return 0L;
        return items.stream().mapToLong(OrderItem::getTotalPriceCents).sum();
    }

    public void markAsPaid() {
        this.status = "PAID";
    }

    public void cancel() {
        this.status = "CANCELLED";
    }

    // Getters
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return items; }
    public Long getTotalAmountCents() { return totalAmountCents; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}