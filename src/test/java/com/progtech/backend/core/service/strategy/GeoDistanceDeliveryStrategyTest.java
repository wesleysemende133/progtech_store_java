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
    void shouldCalculateFeeWithDistance() {
        // BASE_FEE=10000, PRICE_PER_KM=500 -> 10000 + 10*500 = 15000
        long fee = strategy.calculateFeeWithDistance(10.0);
        assertEquals(15000L, fee, "10 km a 5 MT/km deve dar 15000 cêntimos (150.00 MZN)");
    }

    @Test
    void shouldReturnMinimumBaseFeeForZeroDistance() {
        long fee = strategy.calculateFeeWithDistance(0.0);
        assertEquals(10000L, fee, "Distância zero deve retornar a taxa base");
    }

    @Test
    void shouldReturnCorrectProviderName() {
        assertEquals("geoDistanceDelivery", strategy.getProviderName());
    }
}
