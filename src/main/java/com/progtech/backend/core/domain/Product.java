package com.progtech.backend.core.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Product {
    private Long id;
    private Long sellerId;
    private String name;
    private String description;
    private String category;
    private List<String> imageUrls;
    private List<String> availableColors;
    private long priceCents;
    private String currency;
    private int stock;
    private Double latitude;
    private Double longitude;
    private Instant createdAt;

    public Product(Long id, Long sellerId, String name, String description, 
                   String category, List<String> imageUrls, List<String> availableColors, 
                   long priceCents, String currency, int stock, Double latitude, Double longitude, Instant createdAt) {
        this.id = id;
        this.sellerId = sellerId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
        this.availableColors = availableColors != null ? availableColors : new ArrayList<>();
        this.priceCents = priceCents;
        this.currency = currency != null ? currency : "MZN";
        this.stock = stock;
        this.latitude = latitude;
        this.longitude = longitude;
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
    public List<String> getImageUrls() { return imageUrls; }
    public List<String> getAvailableColors() { return availableColors; }
    public long getPriceCents() { return priceCents; }
    public String getCurrency() { return currency; }
    public int getStock() { return stock; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public Instant getCreatedAt() { return createdAt; }
}
