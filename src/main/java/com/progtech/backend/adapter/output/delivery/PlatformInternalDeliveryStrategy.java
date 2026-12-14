package com.progtech.backend.adapter.output.delivery;

import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.stereotype.Component;

@Component("platformInternalDelivery")
public class PlatformInternalDeliveryStrategy extends GeoDistanceDeliveryStrategy {

    private static final long STANDARD_FEE_CENTS = 15000L; // 150,00 MT (quando não há distância/coordenadas)

    @Override
    public String getProviderName() {
        return "PLATFORM_INTERNAL";
    }

    @Override
    public long calculateFee(String destinationAddress) {
        return STANDARD_FEE_CENTS;
    }

    @Override
    public void dispatchOrder(Long orderId, String deliveryAddress) {
        System.out.println("[Platform Internal] Encomenda " + orderId + " atribuída à frota de entregas da ProgTech Store.");
    }
}
