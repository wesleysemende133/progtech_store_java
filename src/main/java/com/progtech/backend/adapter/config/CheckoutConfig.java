package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.service.CheckoutService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CheckoutConfig {

    @Bean
    public CompleteOrderCheckoutUseCase checkoutService(
            CreateOrderUseCase createOrderUseCase,
            ProcessPaymentUseCase processPaymentUseCase,
            OrderRepositoryPort orderRepository
    ) {
        return new CheckoutService(createOrderUseCase, processPaymentUseCase, orderRepository);
    }
}
