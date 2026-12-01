package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.OrderRepositoryPort;

import java.util.List;
import java.util.stream.Collectors;

public class OrderService implements CreateOrderUseCase {

    private final OrderRepositoryPort orderRepositoryPort;
    private final DeliveryContextService deliveryContextService;

    public OrderService(OrderRepositoryPort orderRepositoryPort, DeliveryContextService deliveryContextService) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.deliveryContextService = deliveryContextService;
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        // 1. Obter estratégia de entrega e calcular taxa de frete
        DeliveryStrategy deliveryStrategy = deliveryContextService.getStrategy(command.deliveryProvider());
        long shippingFeeCents = deliveryStrategy.calculateFee(command.deliveryAddress());

        // 2. Mapear itens
        List<OrderItem> items = command.items().stream()
                .map(item -> new OrderItem(
                        null,
                        item.productId(),
                        item.productName(),
                        item.priceCents(),
                        item.quantity()
                ))
                .collect(Collectors.toList());

        // 3. Criar domínio de ordem
        long itemsTotalCents = items.stream()
                .mapToLong(OrderItem::getTotalPriceCents)
                .sum();

        Order order = new Order(
                null,
                command.customerId(),
                items,
                command.deliveryAddress(),
                null,
                null,
                "PENDING",
                itemsTotalCents + shippingFeeCents,
                null
        );

        // 4. Somar a taxa de entrega ao total calculado
        long totalWithShipping = order.getTotalAmountCents() + shippingFeeCents;
        
        // Salvar e despachar na estratégia escolhida
        Order savedOrder = orderRepositoryPort.save(order);
        deliveryStrategy.dispatchOrder(savedOrder.getId(), command.deliveryAddress());

        return savedOrder;
    }
}