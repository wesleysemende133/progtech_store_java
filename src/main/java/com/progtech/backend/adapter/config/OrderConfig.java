package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.DeliveryStrategyResolver;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderConfig {

    @Bean
    public OrderService orderService(
            OrderRepositoryPort orderRepositoryPort,
            ProductRepositoryPort productRepositoryPort,
            DeliveryStrategyResolver deliveryStrategyResolver
    ) {
        return new OrderService(orderRepositoryPort, productRepositoryPort, deliveryStrategyResolver);
    }
}
