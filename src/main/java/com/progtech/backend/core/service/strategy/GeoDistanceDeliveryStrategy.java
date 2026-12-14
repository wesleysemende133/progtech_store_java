package com.progtech.backend.core.service.strategy;

import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component("geoDistanceDelivery")
public class GeoDistanceDeliveryStrategy implements DeliveryStrategy {

    private static final long BASE_FEE_CENTS = 10000L;    // 100.00 MZN (taxa base)
    private static final long PRICE_PER_KM_CENTS = 500L;  // 5.00 MZN por km

    @Override
    public long calculateFee(String deliveryAddress) {
        return BASE_FEE_CENTS;
    }

    /**
     * Calcula a taxa com base numa distância já calculada (em km).
     * Fórmula: taxa base + (distância * 5 MT/km)
     */
    public long calculateFeeWithDistance(double distanceKm) {
        long calculatedFee = (long) (BASE_FEE_CENTS + (distanceKm * PRICE_PER_KM_CENTS));
        return Math.max(calculatedFee, BASE_FEE_CENTS);
    }

    @Override
    public void dispatchOrder(Long orderId, String deliveryAddress) {
        // Lógica de despacho
    }

    @Override
    public String getProviderName() {
        return "geoDistanceDelivery";
    }
}
