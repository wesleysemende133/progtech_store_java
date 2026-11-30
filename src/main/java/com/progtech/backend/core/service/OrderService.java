package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;

import java.util.stream.Collectors;

public class OrderService implements CreateOrderUseCase {

    private final OrderRepositoryPort orderRepository;

    public OrderService(OrderRepositoryPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        var items = command.items().stream()
                .map(i -> new OrderItem(null, i.productId(), i.productName(), i.unitPriceCents(), i.quantity()))
                .collect(Collectors.toList());

        Order order = new Order(null, command.customerId(), items, command.deliveryAddress());
        return orderRepository.save(order);
    }
}