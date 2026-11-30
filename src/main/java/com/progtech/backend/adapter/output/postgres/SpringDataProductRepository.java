package com.progtech.backend.adapter.output.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import com.progtech.backend.adapter.output.postgres.entity.ProductJpaEntity;

public interface SpringDataProductRepository extends JpaRepository<ProductJpaEntity, Long> {
}