package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.DeliveryService;
import com.progtech.backend.core.service.PaymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PaymentConfig {

    @Bean
    public PaymentService paymentService(
            PaymentRepositoryPort paymentRepository,
            OrderRepositoryPort orderRepository,
            ProductRepositoryPort productRepository,
            List<PaymentGatewayPort> paymentGateways,
            DeliveryService deliveryService
    ) {
        return new PaymentService(paymentRepository, orderRepository, productRepository, paymentGateways, deliveryService);
    }
}
