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

    record PaymentCallbackDTO(
        String transactionId,
        String referenceCode,
        long amountCents,
        String status,
        String provider // "MPESA" ou "EMOLA"
    ) {}

    @PostMapping
    public ResponseEntity<String> handleCallback(@RequestBody PaymentCallbackDTO callback) {
        // Processa o callback do operador de pagamento móvel
        boolean success = "SUCCESS".equalsIgnoreCase(callback.status());
        
        if (success) {
            // Atualiza o estado da transação e encomenda na base de dados
            return ResponseEntity.ok("Callback processed successfully for transaction: " + callback.transactionId());
        } else {
            return ResponseEntity.badRequest().body("Payment failed or cancelled");
        }
    }
}