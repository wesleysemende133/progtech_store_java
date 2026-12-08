package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CompleteOrderCheckoutUseCase checkoutUseCase;

    public CheckoutController(CompleteOrderCheckoutUseCase checkoutUseCase) {
        this.checkoutUseCase = checkoutUseCase;
    }

    @PostMapping
    public ResponseEntity<CheckoutResponseDTO> checkout(@RequestBody CheckoutRequest request) {
        List<OrderItem> items = request.items().stream()
                .map(i -> new OrderItem(null, i.productId(), i.productName(), i.priceCents(), i.quantity()))
                .collect(Collectors.toList());

        CompleteOrderCheckoutUseCase.CheckoutCommand command = new CompleteOrderCheckoutUseCase.CheckoutCommand(
                request.buyerId(),
                items,
                request.deliveryAddress(),
                request.deliveryLatitude(),
                request.deliveryLongitude(),
                request.phoneNumber(),
                request.provider(),
                request.totalAmountCents()
        );

        CompleteOrderCheckoutUseCase.CheckoutResult result = checkoutUseCase.completeCheckout(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(new CheckoutResponseDTO(
                result.orderId(),
                result.status(),
                result.totalAmountCents(),
                result.currency(),
                request.deliveryAddress()
        ));
    }

    @PostMapping("/{orderId}/complete")
    public ResponseEntity<CheckoutResponseDTO> completeCheckout(
            @PathVariable Long orderId,
            @RequestParam String paymentReference) {
        Order order = checkoutUseCase.completeCheckout(orderId, paymentReference);
        return ResponseEntity.ok(CheckoutResponseDTO.fromDomain(order));
    }

    public record CheckoutRequest(
            Long buyerId,
            List<ItemRequest> items,
            String deliveryAddress,
            Double deliveryLatitude,
            Double deliveryLongitude,
            String phoneNumber,
            String provider,
            long totalAmountCents
    ) {}

    public record ItemRequest(
            Long productId,
            String productName,
            Long priceCents,
            Integer quantity
    ) {}

    public record CheckoutResponseDTO(
            Long orderId,
            String status,
            long totalAmountCents,
            String currency,
            String deliveryAddress
    ) {
        public static CheckoutResponseDTO fromDomain(Order order) {
            return new CheckoutResponseDTO(
                    order.getId(),
                    order.getStatus(),
                    order.getTotalAmountCents(),
                    order.getCurrency(),
                    order.getDeliveryAddress()
            );
        }
    }
}
