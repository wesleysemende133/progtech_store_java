package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;

import java.util.List;

public interface CompleteOrderCheckoutUseCase {

    // Método principal para processar o checkout e iniciar o pagamento
    CheckoutResult completeCheckout(CheckoutCommand command);

    // Método para concluir o pedido via callback / webhook após confirmação de pagamento
    Order completeCheckout(Long orderId, String paymentReference);

    // Record de Comando de Entrada com suporte a coordenadas geográficas
    record CheckoutCommand(
            Long buyerId,
            List<OrderItem> items,
            String deliveryAddress,
            Double deliveryLatitude,
            Double deliveryLongitude,
            String phoneNumber,
            String provider,
            long totalAmountCents
    ) {}

    // Record de Resultado de Saída
    record CheckoutResult(
            Long orderId,
            long totalAmountCents,
            String currency,
            String status,
            String transactionId
    ) {}
}