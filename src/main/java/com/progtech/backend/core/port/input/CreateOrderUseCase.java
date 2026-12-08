package com.progtech.backend.core.port.input;

import java.util.List;

public interface CreateOrderUseCase {

    record OrderItemCommand(
        Long productId,
        String productName,
        Long priceCents,
        Integer quantity
    ) {}

    record CreateOrderCommand(
        Long customerId,
        String deliveryAddress,
        Double deliveryLatitude,  // Adicionado para suportar geolocalização
        Double deliveryLongitude, // Adicionado para suportar geolocalização
        String deliveryProvider,  // "STORE_INTERNAL", "PLATFORM_INTERNAL", "YANGO"
        List<OrderItemCommand> items
    ) {}

    com.progtech.backend.core.domain.Order createOrder(CreateOrderCommand command);
}