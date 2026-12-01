package com.progtech.backend.core.domain;

import java.time.Instant;

public class Review {
    private Long id;
    private Long productId;
    private Long customerId;
    private int rating; // 1 a 5
    private String comment;
    private Instant createdAt;

    public Review(Long id, Long productId, Long customerId, int rating, String comment, Instant createdAt) {
        this.id = id;
        this.productId = productId;
        this.customerId = customerId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        validate();
    }

    public void validate() {
        if (productId == null) {
            throw new DomainException("O ID do produto é obrigatório para avaliar.");
        }
        if (customerId == null) {
            throw new DomainException("O ID do cliente é obrigatório para avaliar.");
        }
        if (rating < 1 || rating > 5) {
            throw new DomainException("A classificação deve estar entre 1 e 5 estrelas.");
        }
        if (comment == null || comment.isBlank()) {
            throw new DomainException("O comentário não pode estar vazio.");
        }
    }

    // Getters
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public Long getCustomerId() { return customerId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }
}