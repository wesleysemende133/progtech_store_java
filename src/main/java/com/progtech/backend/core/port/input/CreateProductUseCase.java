package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Product;
import java.util.List;

public interface CreateProductUseCase {
    record CreateProductCommand(
        Long sellerId,
        String name,
        String description,
        String category,
        List<String> imageUrls,
        List<String> availableColors,
        long priceCents,
        String currency,
        int stock,
        Double latitude,
        Double longitude
    ) {}

    Product create(CreateProductCommand command);
}
