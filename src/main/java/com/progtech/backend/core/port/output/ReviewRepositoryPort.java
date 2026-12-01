package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.Review;
import java.util.List;

public interface ReviewRepositoryPort {
    Review save(Review review);
    List<Review> findByProductId(Long productId);
}