package com.progtech.backend.core.domain;

import java.time.OffsetDateTime;
import java.util.List;

public class Order {
    private Long id;
    private Long customerId;
    private List<OrderItem> items;
    private Long totalAmountCents;
    private String currency;
    private String status;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private String deliveryAddress;
    private OffsetDateTime createdAt;

    public Order(Long id, Long customerId, List<OrderItem> items, String deliveryAddress,
                 Double deliveryLatitude, Double deliveryLongitude, String status,
                 Long totalAmountCents, OffsetDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.items = items;
        this.deliveryAddress = deliveryAddress;
        this.deliveryLatitude = deliveryLatitude;
        this.deliveryLongitude = deliveryLongitude;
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

    public void markAsOutForDelivery() {
        if (!"PAID".equalsIgnoreCase(this.status)) {
            throw new DomainException("A encomenda precisa estar paga para iniciar a entrega.");
        }
        this.status = "OUT_FOR_DELIVERY";
    }

    public void markAsDelivered() {
        if (!"OUT_FOR_DELIVERY".equalsIgnoreCase(this.status) && !"PAID".equalsIgnoreCase(this.status)) {
            throw new DomainException("A encomenda precisa estar em rota ou paga para ser marcada como entregue.");
        }
        this.status = "DELIVERED";
    }

    public void confirmReceipt() {
        if (!"DELIVERED".equalsIgnoreCase(this.status)) {
            throw new DomainException("A encomenda precisa estar entregue para ser confirmada.");
        }
        this.status = "CONFIRMED";
    }

    public void cancel() {
        this.status = "CANCELLED";
    }

    public static Order create(Long customerId, List<OrderItem> items, String deliveryAddress, Double latitude, Double longitude) {
        return new Order(null, customerId, items, deliveryAddress, latitude, longitude, "PENDING", null, null);
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return items; }
    public Long getTotalAmountCents() { return totalAmountCents; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public Double getDeliveryLatitude() { return deliveryLatitude; }
    public Double getDeliveryLongitude() { return deliveryLongitude; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
