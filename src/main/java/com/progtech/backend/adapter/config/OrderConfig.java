package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.service.DeliveryContextService;
import com.progtech.backend.core.service.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderConfig {

    @Bean
    public OrderService orderService(OrderRepositoryPort orderRepositoryPort, DeliveryContextService deliveryContextService) {
        return new OrderService(orderRepositoryPort, deliveryContextService);
    }
}