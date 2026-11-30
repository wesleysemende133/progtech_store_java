package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.InventoryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryConfig {

    @Bean
    public InventoryService inventoryService(ProductRepositoryPort productRepository) {
        return new InventoryService(productRepository);
    }
}