package com.progtech.backend.adapter.output.gateway;

import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import org.springframework.stereotype.Component;

@Component
public class EmolaPaymentAdapter implements PaymentGatewayPort {

    @Override
    public boolean supports(String paymentMethod) {
        return "EMOLA".equalsIgnoreCase(paymentMethod);
    }

    @Override
    public boolean process(Payment payment, String targetAccount) {
        // Integração com a API da Movitel (e-Mola)
        // Prefixos típicos: 86, 87
        System.out.println("Processando " + payment.getAmountCents() + " MZN via e-Mola para " + targetAccount);
        return targetAccount != null && (targetAccount.startsWith("86") || targetAccount.startsWith("87"));
    }
}