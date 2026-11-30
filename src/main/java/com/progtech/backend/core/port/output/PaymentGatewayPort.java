package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.Payment;

public interface PaymentGatewayPort {
    boolean supports(String paymentMethod);
    boolean process(Payment payment, String targetAccount);
}