package com.progtech.backend.core.domain;

import java.time.Instant;

public class Delivery {
    public enum Status {
        AWAITING_COURIER,
        DISPATCHED,
        DELIVERED,
        CANCELLED
    }

    /**
     * Percentagem da taxa de entrega que o estafeta recebe.
     * Ex.: 100 → o estafeta recebe toda a taxa; 80 → recebe 80%.
     * (Ajusta se o modelo de negócio for diferente.)
     */
    private static final int COURIER_EARNINGS_PERCENT = 100;

    private Long id;
    private Long orderId;
    private Long courierId;              // ← NOVO: quem aceitou a entrega
    private String deliveryAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private long shippingFeeCents;       // taxa que o cliente paga
    private long courierEarningsCents;   // ← NOVO: quanto o estafeta ganha
    private Status status;
    private Instant createdAt;
    private Instant deliveredAt;         // ← NOVO: quando foi entregue

    /**
     * Construtor de compatibilidade (mantém as chamadas antigas a funcionar).
     * courierId = null, courierEarningsCents = shippingFeeCents * %
     * (o valor só passa a contar quando o estafeta aceitar e concluir).
     */
    public Delivery(Long id, Long orderId, String deliveryAddress,
                    Double pickupLatitude, Double pickupLongitude,
                    Double deliveryLatitude, Double deliveryLongitude,
                    long shippingFeeCents, Status status, Instant createdAt) {
        this(id, orderId, null, deliveryAddress,
             pickupLatitude, pickupLongitude, deliveryLatitude, deliveryLongitude,
             shippingFeeCents, computeEarnings(shippingFeeCents),
             status, createdAt, null);
    }

    /**
     * Construtor completo (novo) — com courierId, courierEarningsCents e deliveredAt.
     */
    public Delivery(Long id, Long orderId, Long courierId, String deliveryAddress,
                    Double pickupLatitude, Double pickupLongitude,
                    Double deliveryLatitude, Double deliveryLongitude,
                    long shippingFeeCents, long courierEarningsCents,
                    Status status, Instant createdAt, Instant deliveredAt) {
        if (orderId == null) throw new DomainException("OrderId é obrigatório.");
        if (deliveryAddress == null || deliveryAddress.isBlank())
            throw new DomainException("Endereço de entrega é obrigatório.");
        if (shippingFeeCents < 0)
            throw new DomainException("Taxa de entrega não pode ser negativa.");
        if (courierEarningsCents < 0)
            throw new DomainException("Ganho do estafeta não pode ser negativo.");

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
        this.status = status != null ? status : Status.AWAITING_COURIER;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.deliveredAt = deliveredAt;
    }

    private static long computeEarnings(long shippingFeeCents) {
        return (shippingFeeCents * COURIER_EARNINGS_PERCENT) / 100;
    }

    /**
     * Atribui a entrega a um estafeta (AWAITING_COURIER → DISPATCHED).
     */
    public void assignCourier(Long courierId) {
        if (this.status != Status.AWAITING_COURIER)
            throw new DomainException("Apenas entregas disponíveis podem ser atribuídas.");
        if (courierId == null)
            throw new DomainException("CourierId é obrigatório para atribuir a entrega.");
        this.courierId = courierId;
        this.status = Status.DISPATCHED;
    }

    /**
     * Compatibilidade: atribui sem courierId (não recomendado).
     * Mantém o comportamento antigo (só muda o estado).
     */
    public void assignCourier() {
        if (this.status != Status.AWAITING_COURIER)
            throw new DomainException("Apenas entregas disponíveis podem ser atribuídas.");
        this.status = Status.DISPATCHED;
    }

    public void markAsDelivered() {
        if (this.status != Status.DISPATCHED)
            throw new DomainException("Apenas entregas em rota podem ser concluídas.");
        this.status = Status.DELIVERED;
        this.deliveredAt = Instant.now();
    }

    /**
     * Auto-release pelo Job: só aplica se estiver DISPATCHED.
     * Define deliveredAt (para calcular "ganhos de hoje").
     */
    public void autoDeliver() {
        if (this.status != Status.DISPATCHED) return;
        this.status = Status.DELIVERED;
        this.deliveredAt = Instant.now();
    }

    public void cancel() {
        if (this.status == Status.DELIVERED)
            throw new DomainException("Entregas concluídas não podem ser canceladas.");
        this.status = Status.CANCELLED;
    }

    public void updateStatus(Status newStatus) {
        switch (newStatus) {
            case DISPATCHED -> assignCourier();
            case DELIVERED -> markAsDelivered();
            case CANCELLED -> cancel();
            default -> throw new DomainException("Transição de estado inválida: " + newStatus);
        }
    }

    public boolean isDelivered() {
        return this.status == Status.DELIVERED;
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
    public long getCourierEarningsCents() { return courierEarningsCents; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
}
