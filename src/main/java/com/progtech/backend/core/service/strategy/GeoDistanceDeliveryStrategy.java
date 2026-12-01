package com.progtech.backend.core.service.strategy;

import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.springframework.stereotype.Component;

@Component("geoDistanceDelivery")
public class GeoDistanceDeliveryStrategy implements DeliveryStrategy {

    private static final long BASE_FEE_CENTS = 10000L;    // 100.00 MZN taxa base (convertido para long)
    private static final long PRICE_PER_KM_CENTS = 2500L; // 25.00 MZN por km (convertido para long)

    @Override
    public long calculateFee(String deliveryAddress) {
        // Fallback caso receba apenas a string da morada
        return BASE_FEE_CENTS;
    }

    // Método para cálculo exato com coordenadas
    public long calculateFeeWithCoordinates(double pickupLat, double pickupLon, double deliveryLat, double deliveryLon) {
        double distanceKm = calculateHaversineDistance(pickupLat, pickupLon, deliveryLat, deliveryLon);
        
        // Cálculo em double e conversão segura para long no final
        long calculatedFee = (long) (BASE_FEE_CENTS + (distanceKm * PRICE_PER_KM_CENTS));
        
        // Taxa mínima de segurança
        return Math.max(calculatedFee, BASE_FEE_CENTS);
    }

    public double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Raio da Terra em quilómetros
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c; // Distância em km
    }

    @Override
    public void dispatchOrder(Long orderId, String deliveryAddress) {
        // Lógica de despacho para o serviço de entregas geolocalizado
    }

    @Override
    public String getProviderName() {
        return "geoDistanceDelivery";
    }
}