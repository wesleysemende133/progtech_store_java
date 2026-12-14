package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class DeliveryService implements UpdateDeliveryStatusUseCase {

    private final DeliveryRepositoryPort deliveryRepository;
    private final OrderRepositoryPort orderRepository;
    private final DeliveryContextService deliveryContextService;
    private final DistanceCalculator distanceCalculator;

    public DeliveryService(DeliveryRepositoryPort deliveryRepository,
                           OrderRepositoryPort orderRepository,
                           DeliveryContextService deliveryContextService,
                           DistanceCalculator distanceCalculator) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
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
                hasCoordinates(pickupLat, pickupLon, deliveryLat, deliveryLon)) {
            double distanceKm = distanceCalculator.calculateDistance(pickupLat, pickupLon, deliveryLat, deliveryLon);
            shippingFeeCents = geoStrategy.calculateFeeWithDistance(distanceKm);
        } else {
            shippingFeeCents = strategy.calculateFee(deliveryAddress);
        }

        Delivery delivery = new Delivery(
                null, orderId, deliveryAddress,
                pickupLat, pickupLon,
                deliveryLat, deliveryLon,
                shippingFeeCents,
                Delivery.Status.AWAITING_COURIER,
                Instant.now()
        );

        strategy.dispatchOrder(orderId, deliveryAddress);
        return deliveryRepository.save(delivery);
    }

    private boolean hasCoordinates(Double pickupLat, Double pickupLon,
                                   Double deliveryLat, Double deliveryLon) {
        return pickupLat != null && pickupLon != null
                && deliveryLat != null && deliveryLon != null;
    }

    public List<Delivery> findNearbyDeliveries(double lat, double lng, double radiusKm) {
        return deliveryRepository.findByStatus(Delivery.Status.AWAITING_COURIER).stream()
                .filter(d -> d.getDeliveryLatitude() != null && d.getDeliveryLongitude() != null)
                .filter(d -> distanceCalculator.calculateDistance(lat, lng, d.getDeliveryLatitude(), d.getDeliveryLongitude()) <= radiusKm)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateStatus(UpdateStatusCommand command) {
        Delivery delivery = deliveryRepository.findById(command.deliveryId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Entrega não encontrada com ID: " + command.deliveryId()));

        Delivery.Status newStatus = Delivery.Status.valueOf(command.newStatus());

        if (newStatus == Delivery.Status.DISPATCHED) {
            if (command.courierId() != null) {
                delivery.assignCourier(command.courierId());
            } else {
                delivery.assignCourier();
            }
        } else {
            delivery.updateStatus(newStatus);
        }

        deliveryRepository.save(delivery);

        if (newStatus == Delivery.Status.DELIVERED) {
            Order order = orderRepository.findById(delivery.getOrderId())
                    .orElseThrow(() -> new RuntimeException(
                            "Encomenda não encontrada com ID: " + delivery.getOrderId()));
            order.markAsDelivered();
            orderRepository.save(order);
        }
    }
}
