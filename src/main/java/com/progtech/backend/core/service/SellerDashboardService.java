package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.GetSellerProductsUseCase;
import com.progtech.backend.core.port.output.ProductRepositoryPort;

import java.util.List;

public class SellerDashboardService implements GetSellerProductsUseCase {

    private final ProductRepositoryPort productRepository;

    public SellerDashboardService(ProductRepositoryPort productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> getProductsBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId);
    }
}