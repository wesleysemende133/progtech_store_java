package com.progtech.backend.core.service;

import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.stereotype.Service;

@Service
public class DeliveryFeeService implements CalculateDeliveryFeeUseCase {

    private final GeoDistanceDeliveryStrategy geoStrategy;

    public DeliveryFeeService(GeoDistanceDeliveryStrategy geoStrategy) {
        this.geoStrategy = geoStrategy;
    }

    @Override
    public FeeEstimateResult calculateFee(FeeEstimateCommand command) {
        long feeCents;
        double distanceKm = 0.0;

        if (command.pickupLatitude() != null && command.pickupLongitude() != null &&
            command.deliveryLatitude() != null && command.deliveryLongitude() != null) {
            
            distanceKm = geoStrategy.calculateHaversineDistance(
                command.pickupLatitude(), command.pickupLongitude(),
                command.deliveryLatitude(), command.deliveryLongitude()
            );
            feeCents = geoStrategy.calculateFeeWithCoordinates(
                command.pickupLatitude(), command.pickupLongitude(),
                command.deliveryLatitude(), command.deliveryLongitude()
            );
        } else {
            feeCents = geoStrategy.calculateFee(command.deliveryAddress());
        }

        return new FeeEstimateResult(feeCents, "MZN", distanceKm);
    }
}