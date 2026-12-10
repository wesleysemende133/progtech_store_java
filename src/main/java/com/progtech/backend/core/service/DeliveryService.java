package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class DeliveryService implements UpdateDeliveryStatusUseCase {

    private final DeliveryRepositoryPort deliveryRepository;
    private final OrderRepositoryPort orderRepositoryPort;
    private final DeliveryContextService deliveryContextService;
    private final DistanceCalculator distanceCalculator;

    public DeliveryService(DeliveryRepositoryPort deliveryRepository,
                           OrderRepositoryPort orderRepositoryPort,
                           DeliveryContextService deliveryContextService,
                           DistanceCalculator distanceCalculator) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepositoryPort = orderRepositoryPort;
        this.deliveryContextService = deliveryContextService;
        this.distanceCalculator = distanceCalculator;
    }

    @Transactional
    public Delivery createDeliveryWithGeo(Long orderId, String deliveryAddress,
                                          Double pickupLat, Double pickupLon,
                                          Double deliveryLat, Double deliveryLon,
                                          String providerType) {
        DeliveryStrategy strategy = deliveryContextService.getStrategy(providerType);

        long shippingFeeCents;

        if (strategy instanceof GeoDistanceDeliveryStrategy geoStrategy &&
            pickupLat != null && pickupLon != null && deliveryLat != null && deliveryLon != null) {
            double distanceKm = distanceCalculator.calculateDistance(pickupLat, pickupLon, deliveryLat, deliveryLon);
            shippingFeeCents = geoStrategy.calculateFeeWithDistance(distanceKm);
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
                "AWAITING_COURIER",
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

        // Se a entrega foi concluída, atualiza a Order para DELIVERED
        if ("DELIVERED".equalsIgnoreCase(command.newStatus())) {
            Order order = orderRepositoryPort.findById(delivery.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Encomenda não encontrada com o ID: " + delivery.getOrderId()));
            order.markAsDelivered();
            orderRepositoryPort.save(order);
        }
    }
}
