package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Payment;

public interface ProcessPaymentUseCase {

    record ProcessPaymentCommand(
        Long orderId,
        Long amountCents,
        String paymentMethod,
        String phoneNumberOrCard
    ) {}

    // Inicia o pagamento (envia pedido para o gateway)
    Payment process(ProcessPaymentCommand command);

    // Processa a notificação/callback recebida do webhook do operador móvel (M-Pesa / e-Mola)
    void processCallback(
        String transactionId,
        String referenceCode,
        long amountCents,
        boolean success,
        String provider
    );
}