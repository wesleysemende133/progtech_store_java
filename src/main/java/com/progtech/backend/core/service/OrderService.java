package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DeliveryStrategyResolver;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

public class OrderService implements CreateOrderUseCase {

    private static final double DEFAULT_PICKUP_LAT = -25.9692;
    private static final double DEFAULT_PICKUP_LON = 32.5732;

    private final OrderRepositoryPort orderRepositoryPort;
    private final ProductRepositoryPort productRepositoryPort;
    private final DeliveryStrategyResolver deliveryStrategyResolver;
    private final DistanceCalculator distanceCalculator;
    private final GeoDistanceDeliveryStrategy geoDistanceDeliveryStrategy;

    public OrderService(
            OrderRepositoryPort orderRepositoryPort,
            ProductRepositoryPort productRepositoryPort,
            DeliveryStrategyResolver deliveryStrategyResolver,
            DistanceCalculator distanceCalculator,
            GeoDistanceDeliveryStrategy geoDistanceDeliveryStrategy
    ) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.productRepositoryPort = productRepositoryPort;
        this.deliveryStrategyResolver = deliveryStrategyResolver;
        this.distanceCalculator = distanceCalculator;
        this.geoDistanceDeliveryStrategy = geoDistanceDeliveryStrategy;
    }

    @Override
    @Transactional
    public Order createOrder(CreateOrderCommand command) {
        Double pickupLat = null;
        Double pickupLon = null;

        for (var item : command.items()) {
            Product product = productRepositoryPort.findById(item.productId())
                    .orElseThrow(() -> new DomainException("Produto não encontrado com ID: " + item.productId()));

            if (product.getSellerId().equals(command.customerId())) {
                throw new DomainException("Ação não permitida: Não pode comprar os seus próprios artigos (" + product.getName() + ").");
            }
            if (product.getStock() < item.quantity()) {
                throw new DomainException("Stock insuficiente para o produto: " + product.getName()
                        + ". Disponível: " + product.getStock() + ", Solicitado: " + item.quantity());
            }

            if (pickupLat == null && pickupLon == null
                    && product.getLatitude() != null && product.getLongitude() != null) {
                pickupLat = product.getLatitude();
                pickupLon = product.getLongitude();
            }
        }

        if (pickupLat == null || pickupLon == null) {
            pickupLat = DEFAULT_PICKUP_LAT;
            pickupLon = DEFAULT_PICKUP_LON;
        }

        DeliveryStrategy deliveryStrategy = deliveryStrategyResolver.getStrategy(command.deliveryProvider());
        long shippingFeeCents;

        if (command.deliveryLatitude() != null && command.deliveryLongitude() != null) {
            double distanceKm = distanceCalculator.calculateDistance(
                    pickupLat, pickupLon,
                    command.deliveryLatitude(), command.deliveryLongitude()
            );
            shippingFeeCents = geoDistanceDeliveryStrategy.calculateFeeWithDistance(distanceKm);
        } else {
            shippingFeeCents = deliveryStrategy.calculateFee(command.deliveryAddress());
        }

        List<OrderItem> items = command.items().stream()
                .map(item -> new OrderItem(null, item.productId(), item.productName(), item.priceCents(), item.quantity()))
                .collect(Collectors.toList());

        long itemsTotalCents = items.stream().mapToLong(OrderItem::getTotalPriceCents).sum();

        Order order = new Order(
                null, command.customerId(), items, command.deliveryAddress(),
                command.deliveryLatitude(), command.deliveryLongitude(),
                "PENDING", itemsTotalCents + shippingFeeCents, null
        );

        return orderRepositoryPort.save(order);
    }
}
