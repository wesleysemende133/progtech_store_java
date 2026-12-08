package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataProductRepository extends JpaRepository<ProductJpaEntity, Long> {

    // Método para encontrar produtos por vendedor
    List<ProductJpaEntity> findBySellerId(Long sellerId);

    @Query(value = "SELECT * FROM products p WHERE " +
                   "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:name AS TEXT), '%'))) AND " +
                   "(:category IS NULL OR p.category = :category) AND " +
                   "(:minPrice IS NULL OR p.price_cents >= :minPrice) AND " +
                   "(:maxPrice IS NULL OR p.price_cents <= :maxPrice)", 
           nativeQuery = true)
    List<ProductJpaEntity> findFiltered(
            @Param("name") String name,
            @Param("category") String category,
            @Param("minPrice") Long minPrice,
            @Param("maxPrice") Long maxPrice
    );
}
