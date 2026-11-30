package com.progtech.backend.core.domain;

public class OrderItem {
    private Long id;
    private Long productId;
    private String productName;
    private Long unitPriceCents;
    private Integer quantity;

    public OrderItem(Long id, Long productId, String productName, Long unitPriceCents, Integer quantity) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.unitPriceCents = unitPriceCents;
        this.quantity = quantity;
    }

    public Long getTotalPriceCents() {
        return unitPriceCents * quantity;
    }

    // Getters
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public Long getUnitPriceCents() { return unitPriceCents; }
    public Integer getQuantity() { return quantity; }
}