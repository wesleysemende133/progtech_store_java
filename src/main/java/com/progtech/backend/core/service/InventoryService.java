package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.port.input.UpdateStockUseCase;
import com.progtech.backend.core.port.output.ProductRepositoryPort;

public class InventoryService implements UpdateStockUseCase {

    private final ProductRepositoryPort productRepository;

    public InventoryService(ProductRepositoryPort productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void updateStock(StockUpdateCommand command) {
        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new DomainException("Produto não encontrado com ID: " + command.productId()));

        int targetStock;
        if (command.decrease()) {
            targetStock = product.getStock() - command.quantityChange();
        } else {
            targetStock = product.getStock() + command.quantityChange();
        }

        // O próprio domínio valida se o stock fica negativo através de updateStock
        product.updateStock(targetStock);
        productRepository.save(product);
    }
    public void decreaseStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade a abater deve ser maior que zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + productId));

        if (product.getStock() < quantity) {
            throw new IllegalStateException("Stock insuficiente para o produto: " + product.getName() + 
                    ". Disponível: " + product.getStock() + ", Solicitado: " + quantity);
        }

        // Atualiza o stock do produto
        Product updatedProduct = new Product(
                product.getId(),
                product.getSellerId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getImageUrl(),
                product.getPriceCents(),
                product.getCurrency(),
                product.getStock() - quantity,
                product.getCreatedAt()
        );

        productRepository.save(updatedProduct);
    }
}