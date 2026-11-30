package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Payment;

public interface ProcessPaymentUseCase {

    record ProcessPaymentCommand(
        Long orderId,
        Long amountCents,
        String paymentMethod,
        String phoneNumberOrCard
    ) {}

    Payment process(ProcessPaymentCommand command);
}