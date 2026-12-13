package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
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
    private final OrderRepositoryPort orderRepository;
    private final List<PaymentGatewayPort> paymentGateways;
    private final DeliveryService deliveryService;

    public PaymentService(PaymentRepositoryPort paymentRepository,
                          OrderRepositoryPort orderRepository,
                          List<PaymentGatewayPort> paymentGateways,
                          DeliveryService deliveryService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.paymentGateways = paymentGateways;
        this.deliveryService = deliveryService;
    }

    @Override
    @Transactional
    public Payment process(ProcessPaymentCommand command) {
        PaymentGatewayPort selectedGateway = resolveGateway(command.paymentMethod());

        String transactionId = "TXN-" + System.currentTimeMillis();

        Payment payment = Payment.create(
                command.orderId(),
                command.amountCents(),
                transactionId,
                command.paymentMethod(),
                "PENDING"
        );
        Payment savedPayment = paymentRepository.save(payment);

        boolean success = selectedGateway.process(savedPayment, command.phoneNumberOrCard());

        if (success) {
            savedPayment.markAsSuccess(transactionId);
        } else {
            savedPayment.markAsFailed();
        }
        return paymentRepository.save(savedPayment);
    }

    @Override
    @Transactional
    public void processCallback(String transactionId, String referenceCode, long amountCents, boolean success, String provider) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new DomainException("Pagamento não encontrado para a transação: " + transactionId));

        if (!payment.getPaymentMethod().equalsIgnoreCase(provider)) {
            throw new DomainException("Provider do callback não corresponde ao pagamento: " + provider);
        }
        if (payment.getAmountCents() != amountCents) {
            throw new DomainException("Valor do callback (" + amountCents + ") não corresponde ao pagamento (" + payment.getAmountCents() + ").");
        }

        if (success) {
            payment.markAsSuccess(referenceCode != null ? referenceCode : transactionId);
            paymentRepository.save(payment);

            Order order = orderRepository.findById(payment.getOrderId())
                    .orElseThrow(() -> new DomainException("Encomenda não encontrada com o ID: " + payment.getOrderId()));
            order.markAsPaid();
            orderRepository.save(order);

            // --- NOVO: Criar a entrega automaticamente ---
            // Usa as coordenadas de destino da ordem e do produto (pickup)
            deliveryService.createDeliveryWithGeo(
                    order.getId(),
                    order.getDeliveryAddress(),
                    order.getItems().isEmpty() ? null : order.getItems().get(0).getProductId().doubleValue(), // Fallback
                    null,
                    order.getDeliveryLatitude(),
                    order.getDeliveryLongitude(),
                    "STORE_INTERNAL" // ou "GEO"
            );
        } else {
            payment.markAsFailed();
            paymentRepository.save(payment);
        }
    }

    private PaymentGatewayPort resolveGateway(String paymentMethod) {
        return paymentGateways.stream()
                .filter(g -> g.supports(paymentMethod))
                .findFirst()
                .orElseThrow(() -> new DomainException("Método de pagamento não suportado: " + paymentMethod));
    }
}
