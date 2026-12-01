package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.ReviewRepositoryPort;
import com.progtech.backend.core.service.ReviewService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReviewConfig {

    @Bean
    public ReviewService reviewService(ReviewRepositoryPort reviewRepository) {
        return new ReviewService(reviewRepository);
    }
}