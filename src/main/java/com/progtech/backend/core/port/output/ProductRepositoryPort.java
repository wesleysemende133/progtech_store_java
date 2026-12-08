package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(Long id);
    List<Product> findAll();
    List<Product> findFiltered(String name, String category, Long minPriceCents, Long maxPriceCents);
    List<Product> findBySellerId(Long sellerId);
    void deleteById(Long id); 
}
