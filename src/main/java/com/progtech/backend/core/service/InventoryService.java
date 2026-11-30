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
}