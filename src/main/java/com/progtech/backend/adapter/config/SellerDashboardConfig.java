package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.SellerDashboardService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SellerDashboardConfig {

    @Bean
    public SellerDashboardService sellerDashboardService(ProductRepositoryPort productRepository) {
        return new SellerDashboardService(productRepository);
    }
}