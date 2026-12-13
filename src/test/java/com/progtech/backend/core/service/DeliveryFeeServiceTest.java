package com.progtech.backend.core.service;

import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DeliveryFeeServiceTest {

    @Mock
    private DistanceCalculator distanceCalculator;

    private GeoDistanceDeliveryStrategy geoStrategy;
    private DeliveryFeeService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        geoStrategy = new GeoDistanceDeliveryStrategy();
        service = new DeliveryFeeService(geoStrategy, distanceCalculator);
    }

    @Test
    void shouldCalculateFeeWithCoordinatesUsingDistanceCalculator() {
        when(distanceCalculator.calculateDistance(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(10.0);

        var command = new CalculateDeliveryFeeUseCase.FeeEstimateCommand(
                -25.9692, 32.5732, -25.9553, 32.5892, null
        );
        var result = service.calculateFee(command);

        // BASE_FEE=10000, PRICE_PER_KM=500 -> 10000 + 10*500 = 15000
        assertEquals(15000L, result.feeCents());
        assertEquals(10.0, result.distanceKm(), 0.001);
        verify(distanceCalculator).calculateDistance(-25.9692, 32.5732, -25.9553, 32.5892);
    }

    @Test
    void shouldFallbackToAddressWhenCoordinatesAreMissing() {
        var command = new CalculateDeliveryFeeUseCase.FeeEstimateCommand(
                null, null, null, null, "Av. Julius Nyerere"
        );
        var result = service.calculateFee(command);

        // Fallback: BASE_FEE = 10000
        assertEquals(10000L, result.feeCents());
        assertEquals(0.0, result.distanceKm(), 0.001);
        verifyNoInteractions(distanceCalculator);
    }
}
