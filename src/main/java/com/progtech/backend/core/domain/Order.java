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

    // 1. Construtor usado ao criar um novo pedido (chamado pelo OrderService)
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

    // 2. Construtor usado para re-hidratar a partir da Base de Dados (chamado pelo OrderRepositoryAdapter)
    public Order(Long id, Long customerId, List<OrderItem> items, String deliveryAddress, String status, Long totalAmountCents, OffsetDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.items = items;
        this.deliveryAddress = deliveryAddress;
        this.status = status != null ? status : "PENDING";
        this.currency = "MZN";
        this.totalAmountCents = totalAmountCents != null ? totalAmountCents : calculateTotal();
        this.createdAt = createdAt != null ? createdAt : OffsetDateTime.now();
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

    public static Order create(Long customerId, List<OrderItem> items, String deliveryAddress) {
        return new Order(null, customerId, items, deliveryAddress);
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