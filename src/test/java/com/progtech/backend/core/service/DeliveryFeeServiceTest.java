package com.progtech.backend.core.service;

import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase.FeeEstimateCommand;
import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase.FeeEstimateResult;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryFeeServiceTest {

    private DeliveryFeeService deliveryFeeService;
    private GeoDistanceDeliveryStrategy geoStrategy;

    @BeforeEach
    void setUp() {
        geoStrategy = new GeoDistanceDeliveryStrategy();
        deliveryFeeService = new DeliveryFeeService(geoStrategy);
    }

    @Test
    void shouldCalculateFeeAndDistanceUsingCoordinates() {
        // Arrange: Coordenadas em Maputo (ex: Baixa até Polana)
        double pickupLat = -25.9692;
        double pickupLon = 32.5732;
        double deliveryLat = -25.9553;
        double deliveryLon = 32.5892;

        FeeEstimateCommand command = new FeeEstimateCommand(
                pickupLat, pickupLon,
                deliveryLat, deliveryLon,
                null
        );

        // Act
        FeeEstimateResult result = deliveryFeeService.calculateFee(command);

        // Assert
        assertNotNull(result);
        assertEquals("MZN", result.currency());
        assertTrue(result.feeCents() >= 10000L, "A taxa deve ser no mínimo a base de 100.00 MZN");
        assertTrue(result.distanceKm() > 0.0, "A distância calculada deve ser maior que zero");
    }

    @Test
    void shouldFallbackToBasePathWhenCoordinatesAreMissing() {
        // Arrange: Sem coordenadas, apenas morada textual
        FeeEstimateCommand command = new FeeEstimateCommand(
                null, null,
                null, null,
                "Av. Julius Nyerere, Maputo"
        );

        // Act
        FeeEstimateResult result = deliveryFeeService.calculateFee(command);

        // Assert
        assertNotNull(result);
        assertEquals("MZN", result.currency());
        assertEquals(10000L, result.feeCents(), "Deve retornar a taxa base fixa de fallback");
        assertEquals(0.0, result.distanceKm(), "A distância deve ser 0 quando calculado por fallback textual");
    }
}