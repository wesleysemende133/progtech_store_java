package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<OrderResponseDTO> createOrder(@RequestBody CreateOrderRequest request) {
        var itemsCommand = request.items().stream()
                .map(item -> new CreateOrderUseCase.OrderItemCommand(
                        item.productId(),
                        item.productName(),
                        item.priceCents(),
                        item.quantity()
                ))
                .collect(Collectors.toList());

        var command = new CreateOrderUseCase.CreateOrderCommand(
                request.customerId(),
                request.deliveryAddress(),
                request.deliveryLatitude(),
                request.deliveryLongitude(),
                request.deliveryProvider() != null ? request.deliveryProvider() : "STORE_INTERNAL",
                itemsCommand
        );

        Order order = createOrderUseCase.createOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponseDTO.fromDomain(order));
    }

    public record CreateOrderRequest(
            Long customerId,
            String deliveryAddress,
            Double deliveryLatitude,
            Double deliveryLongitude,
            String deliveryProvider,
            List<OrderItemRequest> items
    ) {}

    public record OrderItemRequest(
            Long productId,
            String productName,
            Long priceCents,
            Integer quantity
    ) {}

    public record OrderResponseDTO(
            Long id,
            Long customerId,
            String status,
            String deliveryAddress,
            long totalAmountCents,
            String currency
    ) {
        public static OrderResponseDTO fromDomain(Order order) {
            return new OrderResponseDTO(
                    order.getId(),
                    order.getCustomerId(),
                    order.getStatus(),
                    order.getDeliveryAddress(),
                    order.getTotalAmountCents(),
                    order.getCurrency()
            );
        }
    }
}