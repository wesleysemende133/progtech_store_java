package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments/webhook")
public class PaymentWebhookController {

    private final ProcessPaymentUseCase processPaymentUseCase;

    public PaymentWebhookController(ProcessPaymentUseCase processPaymentUseCase) {
        this.processPaymentUseCase = processPaymentUseCase;
    }

    public record PaymentCallbackDTO(
        String transactionId,
        String referenceCode,
        long amountCents,
        String status,
        String provider // "MPESA" ou "EMOLA"
    ) {}

    @PostMapping
    public ResponseEntity<String> handleCallback(@RequestBody PaymentCallbackDTO callback) {
        try {
            boolean success = "SUCCESS".equalsIgnoreCase(callback.status());
            
            // Invoca o caso de uso para processar o callback e atualizar a persistência
            processPaymentUseCase.processCallback(
                callback.transactionId(),
                callback.referenceCode(),
                callback.amountCents(),
                success,
                callback.provider()
            );

            if (success) {
                return ResponseEntity.ok("Callback processed successfully for transaction: " + callback.transactionId());
            } else {
                return ResponseEntity.badRequest().body("Payment failed or cancelled for transaction: " + callback.transactionId());
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error processing webhook: " + e.getMessage());
        }
    }
}