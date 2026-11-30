package com.progtech.backend.core.domain;

import java.time.Instant;

public class Product {
    private Long id;
    private Long sellerId;
    private String name;
    private String description;
    private String category;
    private String imageUrl;
    private long priceCents;
    private String currency;
    private int stock;
    private Instant createdAt;

    public Product(Long id, Long sellerId, String name, String description, 
                   String category, String imageUrl, long priceCents, 
                   String currency, int stock, Instant createdAt) {
        this.id = id;
        this.sellerId = sellerId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.imageUrl = imageUrl;
        this.priceCents = priceCents;
        this.currency = currency != null ? currency : "MZN";
        this.stock = stock;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        validate();
    }

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new DomainException("O nome do produto não pode estar vazio.");
        }
        if (priceCents < 0) {
            throw new DomainException("O preço do produto não pode ser negativo.");
        }
        if (stock < 0) {
            throw new DomainException("O stock do produto não pode ser negativo.");
        }
    }

    public void updateStock(int newStock) {
        if (newStock < 0) {
            throw new DomainException("O stock não pode ser negativo.");
        }
        this.stock = newStock;
    }

    // Getters
    public Long getId() { return id; }
    public Long getSellerId() { return sellerId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }
    public long getPriceCents() { return priceCents; }
    public String getCurrency() { return currency; }
    public int getStock() { return stock; }
    public Instant getCreatedAt() { return createdAt; }
}