package com.progtech.backend.adapter.output.persistence;

import com.progtech.backend.core.domain.Review;
import com.progtech.backend.core.port.output.ReviewRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReviewRepositoryAdapter implements ReviewRepositoryPort {

    private final SpringDataReviewRepository repository;

    public ReviewRepositoryAdapter(SpringDataReviewRepository repository) {
        this.repository = repository;
    }

    @Override
    public Review save(Review review) {
        ReviewJpaEntity entity = new ReviewJpaEntity(
            review.getId(),
            review.getProductId(),
            review.getCustomerId(),
            review.getRating(),
            review.getComment(),
            review.getCreatedAt()
        );
        ReviewJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Review> findByProductId(Long productId) {
        return repository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Review toDomain(ReviewJpaEntity entity) {
        return new Review(
            entity.getId(),
            entity.getProductId(),
            entity.getCustomerId(),
            entity.getRating(),
            entity.getComment(),
            entity.getCreatedAt()
        );
    }
}