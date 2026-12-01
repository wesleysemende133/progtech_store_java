package com.progtech.backend.core.port.output;

public interface DeliveryStrategy {
    String getProviderName(); // "STORE_INTERNAL", "PLATFORM_INTERNAL", "YANGO"
    long calculateFee(String destinationAddress);
    void dispatchOrder(Long orderId, String deliveryAddress);
}