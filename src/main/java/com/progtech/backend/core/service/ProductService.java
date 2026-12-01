package com.progtech.backend.core.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;



import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.port.input.CreateProductUseCase.CreateProductCommand;
import com.progtech.backend.core.port.output.ProductRepositoryPort;

public class ProductService implements CreateProductUseCase {

    private final ProductRepositoryPort productRepository;

    public ProductService(ProductRepositoryPort productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product create(CreateProductCommand command) {
        // 1. Instancia a entidade de domínio (a própria entidade valida as regras de negócio)
        Product product = new Product(
            null, // ID gerado pela base de dados
            command.sellerId(),
            command.name(),
            command.description(),
            command.category(),
            command.imageUrl(),
            command.priceCents(),
            command.currency(),
            command.stock(),
            Instant.now()
        );

        // 2. Persiste utilizando a porta de saída
        return productRepository.save(product);
    }

    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> findProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> searchProducts(String name, String category, Long minPriceCents, Long maxPriceCents) {
        return productRepository.findFiltered(name, category, minPriceCents, maxPriceCents);
    }
}