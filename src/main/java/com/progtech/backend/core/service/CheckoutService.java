package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

public class CheckoutService implements CompleteOrderCheckoutUseCase {

    private final CreateOrderUseCase createOrderUseCase;
    private final ProcessPaymentUseCase processPaymentUseCase;
    private final OrderRepositoryPort orderRepository;

    public CheckoutService(
            CreateOrderUseCase createOrderUseCase,
            ProcessPaymentUseCase processPaymentUseCase,
            OrderRepositoryPort orderRepository
    ) {
        this.createOrderUseCase = createOrderUseCase;
        this.processPaymentUseCase = processPaymentUseCase;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public CheckoutResult completeCheckout(CheckoutCommand command) {
        List<CreateOrderUseCase.OrderItemCommand> orderItemCommands = command.items().stream()
                .map(item -> new CreateOrderUseCase.OrderItemCommand(
                        item.getProductId(),
                        item.getProductName(),
                        item.getUnitPriceCents(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        CreateOrderUseCase.CreateOrderCommand orderCommand = new CreateOrderUseCase.CreateOrderCommand(
                command.buyerId(),
                command.deliveryAddress(),
                command.deliveryLatitude(),
                command.deliveryLongitude(),
                command.provider(),
                orderItemCommands
        );

        Order savedOrder = createOrderUseCase.createOrder(orderCommand);

        ProcessPaymentUseCase.ProcessPaymentCommand paymentCommand = new ProcessPaymentUseCase.ProcessPaymentCommand(
                savedOrder.getId(),
                savedOrder.getTotalAmountCents(),
                command.provider(),
                command.phoneNumber()
        );

        Payment savedPayment = processPaymentUseCase.process(paymentCommand);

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
                .orElseThrow(() -> new DomainException("Encomenda não encontrada com o ID: " + orderId));

        order.markAsPaid();
        return orderRepository.save(order);
    }
}
