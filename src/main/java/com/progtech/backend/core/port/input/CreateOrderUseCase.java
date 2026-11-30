package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Order;
import java.util.List;

public interface CreateOrderUseCase {

    record CreateOrderCommand(
        Long customerId,
        String deliveryAddress,
        List<OrderItemCommand> items
    ) {}

    record OrderItemCommand(
        Long productId,
        String productName,
        Long unitPriceCents,
        Integer quantity
    ) {}

    Order createOrder(CreateOrderCommand command);
}