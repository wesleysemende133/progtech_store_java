package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.service.DeliveryContextService;
import com.progtech.backend.core.service.DeliveryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeliveryConfig {

    @Bean
    public DeliveryService deliveryService(DeliveryRepositoryPort deliveryRepository,
                                           DeliveryContextService deliveryContextService) {
        return new DeliveryService(deliveryRepository, deliveryContextService);
    }
}