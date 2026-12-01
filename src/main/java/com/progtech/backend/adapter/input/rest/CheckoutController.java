package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CompleteOrderCheckoutUseCase checkoutUseCase;

    public CheckoutController(CompleteOrderCheckoutUseCase checkoutUseCase) {
        this.checkoutUseCase = checkoutUseCase;
    }

    @PostMapping("/{orderId}/complete")
    public ResponseEntity<CheckoutResponseDTO> completeCheckout(
            @PathVariable Long orderId,
            @RequestParam String paymentReference) {
        
        Order order = checkoutUseCase.completeCheckout(orderId, paymentReference);
        return ResponseEntity.ok(CheckoutResponseDTO.fromDomain(order));
    }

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