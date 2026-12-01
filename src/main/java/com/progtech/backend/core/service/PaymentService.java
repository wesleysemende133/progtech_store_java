package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentService implements ProcessPaymentUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final OrderRepositoryPort orderRepository; // Opcional se for injetado, ou pode ser opcional/nulo se usado apenas no webhook
    private final List<PaymentGatewayPort> paymentGateways;

    public PaymentService(PaymentRepositoryPort paymentRepository, 
                          List<PaymentGatewayPort> paymentGateways) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = null; // Inicializado ou injetado via construtor principal se necessário
        this.paymentGateways = paymentGateways;
    }

    // Construtor completo caso precises do orderRepository para os webhooks
    public PaymentService(PaymentRepositoryPort paymentRepository, 
                          OrderRepositoryPort orderRepository, 
                          List<PaymentGatewayPort> paymentGateways) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.paymentGateways = paymentGateways;
    }

    @Override
    @Transactional
    public Payment process(ProcessPaymentCommand command) {
        // 1. Encontrar o gateway que suporta o método de pagamento
        PaymentGatewayPort selectedGateway = paymentGateways.stream()
                .filter(g -> g.supports(command.paymentMethod()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Método de pagamento não suportado: " + command.paymentMethod()));

        // 2. Gerar ID de transação inicial
        String transactionId = "TXN-" + System.currentTimeMillis();

        // 3. Criar entidade de pagamento com estado PENDING e persistir o registo inicial
        Payment payment = Payment.create(
                command.orderId(),
                command.amountCents(),
                transactionId,
                command.paymentMethod(),
                "PENDING"
        );
        Payment savedPayment = paymentRepository.save(payment);

        // 4. Executar o processamento no gateway (M-Pesa / e-Mola)
        boolean success = selectedGateway.process(savedPayment, command.phoneNumberOrCard());

        if (success) {
            savedPayment.markAsSuccess(transactionId);
            savedPayment = paymentRepository.save(savedPayment);
        }

        return savedPayment;
    }

    @Override
    @Transactional
    public void processCallback(String transactionId, String referenceCode, long amountCents, boolean success, String provider) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado para a transação: " + transactionId));

        if (success) {
            payment.markAsSuccess(transactionId);
            paymentRepository.save(payment);

            if (orderRepository != null) {
                Order order = orderRepository.findById(payment.getOrderId())
                        .orElseThrow(() -> new RuntimeException("Encomenda não encontrada com o ID: " + payment.getOrderId()));
                order.markAsPaid();
                orderRepository.save(order);
            }
        } else {
            paymentRepository.save(payment);
        }
    }
}