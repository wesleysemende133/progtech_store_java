package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.Payment;
import java.util.Optional;

public interface PaymentRepositoryPort {
    Payment save(Payment payment);
    Optional<Payment> findById(Long id);
    Optional<Payment> findByTransactionId(String transactionId);
}