package com.progtech.backend.adapter.output.gateway;

import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import org.springframework.stereotype.Component;

@Component
public class MpesaPaymentAdapter implements PaymentGatewayPort {

    @Override
    public boolean supports(String paymentMethod) {
        return "MPESA".equalsIgnoreCase(paymentMethod);
    }

    @Override
    public boolean process(Payment payment, String targetAccount) {
        // Aqui entraria a integração real com a API do M-Pesa (Vodacom Moçambique)
        // Por enquanto, validamos se o número começa com os prefixos da Vodacom (84, 85)
        System.out.println("Processando " + payment.getAmountCents() + " MZN via M-Pesa para " + targetAccount);
        return targetAccount != null && (targetAccount.startsWith("84") || targetAccount.startsWith("85"));
    }
}