package com.progtech.backend.core.service.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeoDistanceDeliveryStrategyTest {

    private GeoDistanceDeliveryStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new GeoDistanceDeliveryStrategy();
    }

    @Test
    void shouldReturnBaseFeeWhenUsingFallback() {
        long fee = strategy.calculateFee("Av. Julius Nyerere, Maputo");
        assertEquals(10000L, fee, "O fallback deve retornar a taxa base de 10000 cêntimos (100.00 MZN)");
    }

    @Test
    void shouldCalculateHaversineDistanceCorrectly() {
        // Coordenadas aproximadas: Centro de Maputo até Matola
        double lat1 = -25.9692;
        double lon1 = 32.5732;
        double lat2 = -25.5753;
        double lon2 = 32.4636;

        double distance = strategy.calculateHaversineDistance(lat1, lon1, lat2, lon2);
        // Ajusta o intervalo para acomodar a distância real (aprox. 44 km)
        assertTrue(distance > 40.0 && distance < 50.0, "A distância entre Maputo e Matola deve estar aproximada");
    }

    @Test
    void shouldCalculateFeeWithCoordinatesAccurately() {
        // Dois pontos próximos em Maputo
        double lat1 = -25.9692;
        double lon1 = 32.5732;
        double lat2 = -25.9553;
        double lon2 = 32.5892;

        long fee = strategy.calculateFeeWithCoordinates(lat1, lon1, lat2, lon2);
        assertTrue(fee >= 10000L, "A taxa calculada deve ser no mínimo a taxa base de segurança");
    }

    @Test
    void shouldReturnCorrectProviderName() {
        assertEquals("geoDistanceDelivery", strategy.getProviderName());
    }
}