package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.service.DeliveryContextService;
import com.progtech.backend.core.service.DeliveryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeliveryConfig {

    @Bean
    public DeliveryService deliveryService(
            DeliveryRepositoryPort deliveryRepository,
            OrderRepositoryPort orderRepositoryPort,
            DeliveryContextService deliveryContextService,
            DistanceCalculator distanceCalculator
    ) {
        return new DeliveryService(deliveryRepository, orderRepositoryPort, deliveryContextService, distanceCalculator);
    }
}
