package com.progtech.backend.core.service;

import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.stereotype.Service;

@Service
public class DeliveryFeeService implements CalculateDeliveryFeeUseCase {

    private final GeoDistanceDeliveryStrategy geoStrategy;
    private final DistanceCalculator distanceCalculator;

    public DeliveryFeeService(GeoDistanceDeliveryStrategy geoStrategy,
                              DistanceCalculator distanceCalculator) {
        this.geoStrategy = geoStrategy;
        this.distanceCalculator = distanceCalculator;
    }

    @Override
    public FeeEstimateResult calculateFee(FeeEstimateCommand command) {
        long feeCents;
        double distanceKm = 0.0;

        if (command.pickupLatitude() != null && command.pickupLongitude() != null &&
            command.deliveryLatitude() != null && command.deliveryLongitude() != null) {

            distanceKm = distanceCalculator.calculateDistance(
                command.pickupLatitude(), command.pickupLongitude(),
                command.deliveryLatitude(), command.deliveryLongitude()
            );
            feeCents = geoStrategy.calculateFeeWithDistance(distanceKm);
        } else {
            feeCents = geoStrategy.calculateFee(command.deliveryAddress());
        }

        return new FeeEstimateResult(feeCents, "MZN", distanceKm);
    }
}
