package com.progtech.backend.adapter.output.postgres.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "deliveries")
public class DeliveryJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private String deliveryAddress;

    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double deliveryLatitude;
    private Double deliveryLongitude;

    @Column(nullable = false)
    private long shippingFeeCents;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private Instant createdAt;

    public DeliveryJpaEntity() {}

    public DeliveryJpaEntity(Long id, Long orderId, String deliveryAddress, 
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
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters e Setters para todos os campos, incluindo latitudes e longitudes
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