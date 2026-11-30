package com.progtech.backend.core.port.output;

import java.util.List;
import java.util.Optional;

import com.progtech.backend.core.domain.Product;

public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(Long id);
    List<Product> findAll();
    void delete(Long id);
}