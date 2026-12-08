package com.progtech.backend.adapter.output.postgres;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.progtech.backend.adapter.output.postgres.entity.ProductJpaEntity;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.output.ProductRepositoryPort;

@Repository
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    private final SpringDataProductRepository repository;

    public ProductRepositoryAdapter(SpringDataProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = toJpaEntity(product);
        ProductJpaEntity savedEntity = repository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    // Mappers (conversores entre Domínio e JPA)
    private ProductJpaEntity toJpaEntity(Product product) {
        return new ProductJpaEntity(
                product.getId(),
                product.getSellerId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getImageUrls(),
                product.getAvailableColors(),
                product.getPriceCents(),
                product.getCurrency(),
                product.getStock(),
                product.getLatitude(),
                product.getLongitude(),
                product.getCreatedAt()
        );
    }

    private Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getSellerId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getImageUrls(),
                entity.getAvailableColors(),
                entity.getPriceCents(),
                entity.getCurrency(),
                entity.getStock(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getCreatedAt()
        );
    }

    @Override
    public List<Product> findFiltered(String name, String category, Long minPriceCents, Long maxPriceCents) {
        return repository.findFiltered(name, category, minPriceCents, maxPriceCents).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findBySellerId(Long sellerId) {
        return repository.findBySellerId(sellerId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
}
