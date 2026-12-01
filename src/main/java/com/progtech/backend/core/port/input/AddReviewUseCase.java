package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Review;

public interface AddReviewUseCase {

    record AddReviewCommand(
        Long productId,
        Long customerId,
        int rating,
        String comment
    ) {}

    Review addReview(AddReviewCommand command);
}