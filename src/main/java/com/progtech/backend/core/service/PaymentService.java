package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import java.util.List;

public class PaymentService implements ProcessPaymentUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final List<PaymentGatewayPort> paymentGateways;

    public PaymentService(PaymentRepositoryPort paymentRepository, List<PaymentGatewayPort> paymentGateways) {
        this.paymentRepository = paymentRepository;
        this.paymentGateways = paymentGateways;
    }

    @Override
    public Payment process(ProcessPaymentCommand command) {
        // Encontrar o gateway adequado de forma explícita e compatível
        PaymentGatewayPort gateway = null;
        for (PaymentGatewayPort g : paymentGateways) {
            if (g.supports(command.paymentMethod())) {
                gateway = g;
                break;
            }
        }

        if (gateway == null) {
            throw new IllegalArgumentException("Método de pagamento não suportado: " + command.paymentMethod());
        }

        // Criar registo inicial em Meticais (MZN)
        Payment payment = new Payment(null, command.orderId(), command.amountCents(), "MZN", command.paymentMethod(), "PENDING", null, null);
        Payment savedPayment = paymentRepository.save(payment);

        // Processar pagamento externamente
        boolean success = gateway.process(savedPayment, command.phoneNumberOrCard());

        if (success) {
            savedPayment.markAsSuccess("TXN_" + System.currentTimeMillis());
        } else {
            savedPayment.markAsFailed();
        }

        return paymentRepository.save(savedPayment);
    }
}