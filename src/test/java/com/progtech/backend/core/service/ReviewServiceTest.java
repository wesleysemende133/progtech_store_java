package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Review;
import com.progtech.backend.core.port.input.AddReviewUseCase;
import com.progtech.backend.core.port.output.ReviewRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReviewServiceTest {

    private ReviewRepositoryPort reviewRepositoryPort;
    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewRepositoryPort = mock(ReviewRepositoryPort.class);
        reviewService = new ReviewService(reviewRepositoryPort);
    }

    @Test
    void shouldAddReviewSuccessfully() {
        // Given
        var command = new AddReviewUseCase.AddReviewCommand(1L, 10L, 5, "Excelente produto!");
        
        when(reviewRepositoryPort.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            return new Review(1L, r.getProductId(), r.getCustomerId(), r.getRating(), r.getComment(), r.getCreatedAt());
        });

        // When
        Review created = reviewService.addReview(command);

        // Then
        assertNotNull(created);
        assertEquals(5, created.getRating());
        assertEquals("Excelente produto!", created.getComment());
        verify(reviewRepositoryPort, times(1)).save(any(Review.class));
    }

    @Test
    void shouldThrowExceptionWhenRatingIsInvalid() {
        // Given - Rating acima de 5
        var command = new AddReviewUseCase.AddReviewCommand(1L, 10L, 6, "Muito bom!");

        // When & Then
        DomainException exception = assertThrows(
            DomainException.class,
            () -> reviewService.addReview(command)
        );

        assertEquals("A classificação deve estar entre 1 e 5 estrelas.", exception.getMessage());
        verify(reviewRepositoryPort, never()).save(any(Review.class));
    }

    @Test
    void shouldReturnReviewsByProduct() {
        // Given
        Review r1 = new Review(1L, 1L, 10L, 5, "Bom", Instant.now());
        Review r2 = new Review(2L, 1L, 11L, 4, "Razoável", Instant.now());

        when(reviewRepositoryPort.findByProductId(1L)).thenReturn(List.of(r1, r2));

        // When
        List<Review> reviews = reviewService.getReviewsByProduct(1L);

        // Then
        assertEquals(2, reviews.size());
        verify(reviewRepositoryPort, times(1)).findByProductId(1L);
    }
}