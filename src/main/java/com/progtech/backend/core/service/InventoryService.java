package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Product;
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

        int targetStock = command.decrease()
                ? product.getStock() - command.quantityChange()
                : product.getStock() + command.quantityChange();

        product.updateStock(targetStock);
        productRepository.save(product);
    }

    public void decreaseStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new DomainException("A quantidade a abater deve ser maior que zero.");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new DomainException("Produto não encontrado com ID: " + productId));

        if (product.getStock() < quantity) {
            throw new DomainException("Stock insuficiente para o produto: " + product.getName()
                    + ". Disponível: " + product.getStock() + ", Solicitado: " + quantity);
        }
        product.updateStock(product.getStock() - quantity);
        productRepository.save(product);
    }
}
