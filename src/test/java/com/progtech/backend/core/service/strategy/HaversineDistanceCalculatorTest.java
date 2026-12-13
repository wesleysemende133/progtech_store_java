package com.progtech.backend.core.service.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HaversineDistanceCalculatorTest {

    private HaversineDistanceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new HaversineDistanceCalculator();
    }

    @Test
    void shouldCalculateDistanceBetweenMaputoAndMatola() {
        double distance = calculator.calculateDistance(-25.9692, 32.5732, -25.5753, 32.4636);
        assertTrue(distance > 40.0 && distance < 50.0);
    }

    @Test
    void shouldReturnZeroForSamePoint() {
        double distance = calculator.calculateDistance(-25.9692, 32.5732, -25.9692, 32.5732);
        assertEquals(0.0, distance, 0.001);
    }
}
