package com.progtech.backend.adapter.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SpringDataReviewRepository extends JpaRepository<ReviewJpaEntity, Long> {
    List<ReviewJpaEntity> findByProductIdOrderByCreatedAtDesc(Long productId);
}