package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService implements CompleteOrderCheckoutUseCase {

    private final OrderRepositoryPort orderRepository;
    private final InventoryService inventoryService;
    private final DeliveryService deliveryService;

    public CheckoutService(OrderRepositoryPort orderRepository,
                           InventoryService inventoryService,
                           DeliveryService deliveryService) {
        this.orderRepository = orderRepository;
        this.inventoryService = inventoryService;
        this.deliveryService = deliveryService;
    }

    @Override
    @Transactional
    public Order completeCheckout(Long orderId, String paymentReference) {
        // 1. Encontrar o pedido
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado com ID: " + orderId));

        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("O pedido já foi processado ou cancelado.");
        }

        // 2. Marcar como pago
        order.markAsPaid();
        Order savedOrder = orderRepository.save(order);

        // 3. Abater o stock de cada item do pedido
        order.getItems().forEach(item -> {
            inventoryService.decreaseStock(item.getProductId(), item.getQuantity());
        });

        // 4. Iniciar a entrega (atribuindo a taxa e estratégia)
        deliveryService.createDelivery(
                savedOrder.getId(),
                savedOrder.getDeliveryAddress(),
                "STORE_INTERNAL" // Poderia vir configurado no pedido
        );

        return savedOrder;
    }
}