package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class DeliveryService implements UpdateDeliveryStatusUseCase {

    private final DeliveryRepositoryPort deliveryRepository;
    private final DeliveryContextService deliveryContextService;

    public DeliveryService(DeliveryRepositoryPort deliveryRepository, DeliveryContextService deliveryContextService) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryContextService = deliveryContextService;
    }

    @Transactional
    public Delivery createDeliveryWithGeo(Long orderId, String deliveryAddress, 
                                          Double pickupLat, Double pickupLon, 
                                          Double deliveryLat, Double deliveryLon, 
                                          String providerType) {
        DeliveryStrategy strategy = deliveryContextService.getStrategy(providerType);
        
        long shippingFeeCents;
        
        // Se a estratégia suportar cálculo por coordenadas e as coordenadas existirem
        if (strategy instanceof GeoDistanceDeliveryStrategy geoStrategy && 
            pickupLat != null && pickupLon != null && deliveryLat != null && deliveryLon != null) {
            shippingFeeCents = geoStrategy.calculateFeeWithCoordinates(pickupLat, pickupLon, deliveryLat, deliveryLon);
        } else {
            shippingFeeCents = strategy.calculateFee(deliveryAddress);
        }

        Delivery delivery = new Delivery(
                null,
                orderId,
                deliveryAddress,
                pickupLat,
                pickupLon,
                deliveryLat,
                deliveryLon,
                shippingFeeCents,
                "PREPARING",
                Instant.now()
        );

        strategy.dispatchOrder(orderId, deliveryAddress);
        return deliveryRepository.save(delivery);
    }

    @Override
    @Transactional
    public void updateStatus(UpdateStatusCommand command) {
        Delivery delivery = deliveryRepository.findById(command.deliveryId())
                .orElseThrow(() -> new IllegalArgumentException("Entrega não encontrada com ID: " + command.deliveryId()));

        delivery.updateStatus(command.newStatus());
        deliveryRepository.save(delivery);
    }
}