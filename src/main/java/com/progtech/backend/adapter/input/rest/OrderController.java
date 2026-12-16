package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import com.progtech.backend.core.service.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final OrderRepositoryPort orderRepository;
    private final UserRepositoryPort userRepository;
    private final DeliveryRepositoryPort deliveryRepository;
    private final DeliveryService deliveryService;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                           OrderRepositoryPort orderRepository,
                           UserRepositoryPort userRepository,
                           DeliveryRepositoryPort deliveryRepository,
                           DeliveryService deliveryService) {
        this.createOrderUseCase = createOrderUseCase;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.deliveryRepository = deliveryRepository;
        this.deliveryService = deliveryService;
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

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> o.getCustomerId().equals(user.getId()))
                .collect(Collectors.toList());

        List<OrderResponseDTO> response = orders.stream()
                .map(o -> OrderResponseDTO.fromDomain(
                        o,
                        deliveryRepository.findByOrderId(o.getId()).orElse(null)
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/confirm-receipt")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> confirmReceipt(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Encomenda não encontrada"));

        if (!order.getCustomerId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }

        order.confirmReceipt();
        orderRepository.save(order);

        deliveryRepository.findByOrderId(order.getId())
                .ifPresent(d -> deliveryService.settleEarningsOnCustomerConfirmation(d.getId()));

        return ResponseEntity.ok().build();
    }

    // --- DTOs ---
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
            String deliveryStatus,
            String deliveryAddress,
            long totalAmountCents,
            String currency,
            OffsetDateTime createdAt
    ) {
        public static OrderResponseDTO fromDomain(Order order) {
            return fromDomain(order, null);
        }

        public static OrderResponseDTO fromDomain(Order order, Delivery delivery) {
            return new OrderResponseDTO(
                    order.getId(),
                    order.getCustomerId(),
                    order.getStatus(),
                    delivery != null && delivery.getStatus() != null ? delivery.getStatus().name() : null,
                    order.getDeliveryAddress(),
                    order.getTotalAmountCents(),
                    order.getCurrency(),
                    order.getCreatedAt()
            );
        }
    }
}
