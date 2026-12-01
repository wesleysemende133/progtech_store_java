package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Review;
import java.util.List;

public interface GetProductReviewsUseCase {
    List<Review> getReviewsByProduct(Long productId);
}