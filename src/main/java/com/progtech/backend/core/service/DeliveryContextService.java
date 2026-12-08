package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DeliveryStrategyResolver;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class DeliveryContextService implements DeliveryStrategyResolver {

    private final Map<String, DeliveryStrategy> strategies;

    public DeliveryContextService(Map<String, DeliveryStrategy> strategies) {
        this.strategies = strategies;
    }

    @Override
    public DeliveryStrategy getStrategy(String provider) {
        String key = switch (provider.toUpperCase()) {
            case "STORE_INTERNAL" -> "storeInternalDelivery";
            case "PLATFORM_INTERNAL" -> "platformInternalDelivery";
            case "YANGO" -> "yangoDelivery";
            default -> throw new DomainException("Provedor de entrega desconhecido: " + provider);
        };
        return Optional.ofNullable(strategies.get(key))
                .orElseThrow(() -> new DomainException("Estratégia de entrega não encontrada para: " + provider));
    }
}
