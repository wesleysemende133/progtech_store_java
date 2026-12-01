package com.progtech.backend.core.domain;

import java.time.Instant;

public class Delivery {
    private Long id;
    private Long orderId;
    private String deliveryAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private long shippingFeeCents;
    private String status; // PREPARING, DISPATCHED, DELIVERED, CANCELLED
    private Instant createdAt;

    public Delivery(Long id, Long orderId, String deliveryAddress, 
                    Double pickupLatitude, Double pickupLongitude, 
                    Double deliveryLatitude, Double deliveryLongitude, 
                    long shippingFeeCents, String status, Instant createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.deliveryAddress = deliveryAddress;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.deliveryLatitude = deliveryLatitude;
        this.deliveryLongitude = deliveryLongitude;
        this.shippingFeeCents = shippingFeeCents;
        this.status = status != null ? status : "PREPARING";
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public void updateStatus(String newStatus) {
    if ("DELIVERED".equalsIgnoreCase(newStatus) && !"DISPATCHED".equalsIgnoreCase(this.status) && !"OUT_FOR_DELIVERY".equalsIgnoreCase(this.status)) {
        throw new DomainException("Apenas entregas despachadas podem ser marcadas como entregues.");
    }
        this.status = newStatus;
    }

    // Getters
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public Double getPickupLatitude() { return pickupLatitude; }
    public Double getPickupLongitude() { return pickupLongitude; }
    public Double getDeliveryLatitude() { return deliveryLatitude; }
    public Double getDeliveryLongitude() { return deliveryLongitude; }
    public long getShippingFeeCents() { return shippingFeeCents; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}