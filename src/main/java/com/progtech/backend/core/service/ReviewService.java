package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Review;
import com.progtech.backend.core.port.input.AddReviewUseCase;
import com.progtech.backend.core.port.input.GetProductReviewsUseCase;
import com.progtech.backend.core.port.output.ReviewRepositoryPort;

import java.time.Instant;
import java.util.List;

public class ReviewService implements AddReviewUseCase, GetProductReviewsUseCase {

    private final ReviewRepositoryPort reviewRepository;

    public ReviewService(ReviewRepositoryPort reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review addReview(AddReviewCommand command) {
        Review review = new Review(
            null,
            command.productId(),
            command.customerId(),
            command.rating(),
            command.comment(),
            Instant.now()
        );
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductId(productId);
    }
}