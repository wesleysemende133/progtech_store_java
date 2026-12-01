package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Order;

public interface CompleteOrderCheckoutUseCase {
    Order completeCheckout(Long orderId, String paymentReference);
}