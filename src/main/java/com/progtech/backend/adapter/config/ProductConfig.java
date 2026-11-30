package com.progtech.backend.adapter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.ProductService;

@Configuration
public class ProductConfig {

    @Bean
    public ProductService productService(ProductRepositoryPort productRepositoryPort) {
        return new ProductService(productRepositoryPort);
    }
}