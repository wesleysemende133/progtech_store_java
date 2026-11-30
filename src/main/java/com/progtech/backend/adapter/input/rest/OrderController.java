package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequestDTO request) {
        var itemsCommand = request.items().stream()
                .map(i -> new CreateOrderUseCase.OrderItemCommand(i.productId(), i.productName(), i.unitPriceCents(), i.quantity()))
                .collect(Collectors.toList());

        var command = new CreateOrderUseCase.CreateOrderCommand(request.customerId(), request.deliveryAddress(), itemsCommand);
        Order order = createOrderUseCase.createOrder(command);
        return ResponseEntity.ok(order);
    }

    public record OrderRequestDTO(
        Long customerId,
        String deliveryAddress,
        List<OrderItemDTO> items
    ) {}

    public record OrderItemDTO(
        Long productId,
        String productName,
        Long unitPriceCents,
        Integer quantity
    ) {}
}