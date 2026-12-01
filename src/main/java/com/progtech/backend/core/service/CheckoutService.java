package com.progtech.backend.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;

import java.util.List;

@Service
public class CheckoutService implements CompleteOrderCheckoutUseCase {

    private final OrderRepositoryPort orderRepository;
    private final PaymentRepositoryPort paymentRepository;
    private final List<PaymentGatewayPort> paymentGateways; // Injeta todos os adaptadores disponíveis

    public CheckoutService(OrderRepositoryPort orderRepository,
                           PaymentRepositoryPort paymentRepository,
                           List<PaymentGatewayPort> paymentGateways) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentGateways = paymentGateways;
    }

    @Override
    @Transactional
    public CheckoutResult completeCheckout(CheckoutCommand command) {
        // 1. Criar e persistir a encomenda no domínio com latitude e longitude
        Order order = Order.create(
                command.buyerId(),
                command.items(),
                command.deliveryAddress(),
                command.deliveryLatitude(),  // Latitude do destino de entrega
                command.deliveryLongitude()  // Longitude do destino de entrega
        );
        Order savedOrder = orderRepository.save(order);

        // 2. Registar o pagamento inicial como PENDING
        String simulatedTxnId = "TXN-" + System.currentTimeMillis();
        Payment payment = Payment.create(
                savedOrder.getId(),
                savedOrder.getTotalAmountCents(),
                simulatedTxnId,
                command.provider(),
                "PENDING"
        );
        Payment savedPayment = paymentRepository.save(payment);

        // 3. Encontrar o gateway que suporta o provedor e processar
        PaymentGatewayPort selectedGateway = paymentGateways.stream()
                .filter(g -> g.supports(command.provider()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Método de pagamento não suportado: " + command.provider()));

        boolean paymentSuccess = selectedGateway.process(savedPayment, command.phoneNumber());

        if (paymentSuccess) {
            savedPayment.markAsSuccess(simulatedTxnId);
            paymentRepository.save(savedPayment);
            savedOrder.markAsPaid();
            orderRepository.save(savedOrder);
        }

        return new CheckoutResult(
                savedOrder.getId(),
                savedOrder.getTotalAmountCents(),
                "MZN",
                savedPayment.getStatus(),
                savedPayment.getTransactionId()
        );
    }

    @Override
    @Transactional
    public Order completeCheckout(Long orderId, String paymentReference) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Encomenda não encontrada com o ID: " + orderId));
        
        order.markAsPaid();
        Order savedOrder = orderRepository.save(order);

        paymentRepository.findById(orderId).ifPresent(payment -> {
            payment.markAsSuccess(paymentReference);
            paymentRepository.save(payment);
        });

        return savedOrder;
    }
}