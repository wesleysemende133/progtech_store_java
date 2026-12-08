package com.progtech.backend.core.port.output;

public interface DeliveryStrategyResolver {
    DeliveryStrategy getStrategy(String provider);
}
