package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DeliveryStrategyResolver;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

public class OrderService implements CreateOrderUseCase {

    private final OrderRepositoryPort orderRepositoryPort;
    private final ProductRepositoryPort productRepositoryPort;
    private final DeliveryStrategyResolver deliveryStrategyResolver;

    public OrderService(
            OrderRepositoryPort orderRepositoryPort,
            ProductRepositoryPort productRepositoryPort,
            DeliveryStrategyResolver deliveryStrategyResolver
    ) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.productRepositoryPort = productRepositoryPort;
        this.deliveryStrategyResolver = deliveryStrategyResolver;
    }

    @Override
    @Transactional
    public Order createOrder(CreateOrderCommand command) {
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
        }

        DeliveryStrategy deliveryStrategy = deliveryStrategyResolver.getStrategy(command.deliveryProvider());
        long shippingFeeCents = deliveryStrategy.calculateFee(command.deliveryAddress());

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
