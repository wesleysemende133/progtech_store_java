package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Review;
import com.progtech.backend.core.port.input.AddReviewUseCase;
import com.progtech.backend.core.port.input.GetProductReviewsUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final AddReviewUseCase addReviewUseCase;
    private final GetProductReviewsUseCase getProductReviewsUseCase;

    public ReviewController(AddReviewUseCase addReviewUseCase, GetProductReviewsUseCase getProductReviewsUseCase) {
        this.addReviewUseCase = addReviewUseCase;
        this.getProductReviewsUseCase = getProductReviewsUseCase;
    }

    @PostMapping
    public ResponseEntity<ReviewResponseDTO> addReview(@RequestBody AddReviewRequest request) {
        var command = new AddReviewUseCase.AddReviewCommand(
            request.productId(),
            request.customerId(),
            request.rating(),
            request.comment()
        );
        Review created = addReviewUseCase.addReview(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponseDTO.fromDomain(created));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ReviewResponseDTO>> getProductReviews(@PathVariable Long productId) {
        List<ReviewResponseDTO> reviews = getProductReviewsUseCase.getReviewsByProduct(productId)
                .stream()
                .map(ReviewResponseDTO::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(reviews);
    }
    
    @GetMapping("/product/{productId}/summary")
    public ResponseEntity<ProductRatingSummaryDTO> getProductRatingSummary(@PathVariable Long productId) {
        List<Review> reviews = getProductReviewsUseCase.getReviewsByProduct(productId);
        
        int totalReviews = reviews.size();
        double averageRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        // Arredonda a média para 1 casa decimal (ex: 4.5)
        double roundedAverage = Math.round(averageRating * 10.0) / 10.0;

        return ResponseEntity.ok(new ProductRatingSummaryDTO(
                productId,
                roundedAverage,
                totalReviews
        ));
    }

    public record ProductRatingSummaryDTO(
            Long productId,
            double averageRating,
            int totalReviews
    ) {}

    public record AddReviewRequest(
        Long productId,
        Long customerId,
        int rating,
        String comment
    ) {}

    public record ReviewResponseDTO(
        Long id,
        Long productId,
        Long customerId,
        int rating,
        String comment,
        Instant createdAt
    ) {
        public static ReviewResponseDTO fromDomain(Review review) {
            return new ReviewResponseDTO(
                review.getId(),
                review.getProductId(),
                review.getCustomerId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
            );
        }
    }
}