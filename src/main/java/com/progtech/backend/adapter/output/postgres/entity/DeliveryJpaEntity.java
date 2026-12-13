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

    @Column(name = "courier_id")
    private Long courierId;

    @Column(nullable = false)
    private String deliveryAddress;

    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double deliveryLatitude;
    private Double deliveryLongitude;

    @Column(nullable = false)
    private long shippingFeeCents;

    // ⚠️ Usar Long (wrapper) para permitir NULL na BD (registos antigos)
    @Column(name = "courier_earnings_cents")
    private Long courierEarningsCents;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    public DeliveryJpaEntity() {}

    public DeliveryJpaEntity(Long id, Long orderId, Long courierId, String deliveryAddress,
                             Double pickupLatitude, Double pickupLongitude,
                             Double deliveryLatitude, Double deliveryLongitude,
                             long shippingFeeCents, long courierEarningsCents,
                             String status, Instant createdAt, Instant deliveredAt) {
        this.id = id;
        this.orderId = orderId;
        this.courierId = courierId;
        this.deliveryAddress = deliveryAddress;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.deliveryLatitude = deliveryLatitude;
        this.deliveryLongitude = deliveryLongitude;
        this.shippingFeeCents = shippingFeeCents;
        this.courierEarningsCents = courierEarningsCents;
        this.status = status;
        this.createdAt = createdAt;
        this.deliveredAt = deliveredAt;
    }

    // Construtor de compatibilidade (antigo)
    public DeliveryJpaEntity(Long id, Long orderId, String deliveryAddress,
                             Double pickupLatitude, Double pickupLongitude,
                             Double deliveryLatitude, Double deliveryLongitude,
                             long shippingFeeCents, String status, Instant createdAt) {
        this(id, orderId, null, deliveryAddress,
             pickupLatitude, pickupLongitude, deliveryLatitude, deliveryLongitude,
             shippingFeeCents, shippingFeeCents, status, createdAt, null);
    }

    // Getters
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getCourierId() { return courierId; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public Double getPickupLatitude() { return pickupLatitude; }
    public Double getPickupLongitude() { return pickupLongitude; }
    public Double getDeliveryLatitude() { return deliveryLatitude; }
    public Double getDeliveryLongitude() { return deliveryLongitude; }
    public long getShippingFeeCents() { return shippingFeeCents; }

    // Getter com fallback: NULL na BD → 0 no domínio
    public long getCourierEarningsCents() {
        return courierEarningsCents != null ? courierEarningsCents : 0L;
    }

    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
}
