package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentService implements ProcessPaymentUseCase {

    private static final double DEFAULT_PICKUP_LAT = -25.9692;
    private static final double DEFAULT_PICKUP_LON = 32.5732;

    private final PaymentRepositoryPort paymentRepository;
    private final OrderRepositoryPort orderRepository;
    private final ProductRepositoryPort productRepository;
    private final List<PaymentGatewayPort> paymentGateways;
    private final DeliveryService deliveryService;

    public PaymentService(PaymentRepositoryPort paymentRepository,
                          OrderRepositoryPort orderRepository,
                          ProductRepositoryPort productRepository,
                          List<PaymentGatewayPort> paymentGateways,
                          DeliveryService deliveryService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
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
            paymentRepository.save(savedPayment);

            confirmOrderAndCreateDelivery(
                    orderRepository.findById(command.orderId())
                            .orElseThrow(() -> new DomainException("Encomenda não encontrada com o ID: " + command.orderId()))
            );
        } else {
            savedPayment.markAsFailed();
            paymentRepository.save(savedPayment);
        }
        return savedPayment;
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
            confirmOrderAndCreateDelivery(order);
        } else {
            payment.markAsFailed();
            paymentRepository.save(payment);
        }
    }

    private void confirmOrderAndCreateDelivery(Order order) {
        order.markAsPaid();
        orderRepository.save(order);

        Double pickupLat = null;
        Double pickupLon = null;

        if (order.getItems() != null) {
            for (var item : order.getItems()) {
                Product product = productRepository.findById(item.getProductId()).orElse(null);
                if (product != null && product.getLatitude() != null && product.getLongitude() != null) {
                    pickupLat = product.getLatitude();
                    pickupLon = product.getLongitude();
                    break;
                }
            }
        }

        if (pickupLat == null || pickupLon == null) {
            pickupLat = DEFAULT_PICKUP_LAT;
            pickupLon = DEFAULT_PICKUP_LON;
        }

        deliveryService.createDeliveryWithGeo(
                order.getId(),
                order.getDeliveryAddress(),
                pickupLat,
                pickupLon,
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                "PLATFORM_INTERNAL"
        );
    }

    private PaymentGatewayPort resolveGateway(String paymentMethod) {
        return paymentGateways.stream()
                .filter(g -> g.supports(paymentMethod))
                .findFirst()
                .orElseThrow(() -> new DomainException("Método de pagamento não suportado: " + paymentMethod));
    }
}
