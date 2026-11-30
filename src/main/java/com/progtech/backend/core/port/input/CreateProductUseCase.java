package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Product;

public interface CreateProductUseCase {
    record CreateProductCommand(
        Long sellerId,
        String name,
        String description,
        String category,
        String imageUrl,
        long priceCents,
        String currency,
        int stock
    ) {}

    Product create(CreateProductCommand command);
}