package com.progtech.backend.core.port.input;

public interface CalculateDeliveryFeeUseCase {
    FeeEstimateResult calculateFee(FeeEstimateCommand command);

    record FeeEstimateCommand(
        Double pickupLatitude,
        Double pickupLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        String deliveryAddress
    ) {}

    record FeeEstimateResult(
        long feeCents,
        String currency,
        double distanceKm
    ) {}
}