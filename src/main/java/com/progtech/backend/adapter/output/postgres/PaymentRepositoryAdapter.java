package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.PaymentJpaEntity;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final SpringDataPaymentRepository repository;

    public PaymentRepositoryAdapter(SpringDataPaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentJpaEntity entity = toEntity(payment);
        PaymentJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByTransactionId(String transactionId) {
        return repository.findByTransactionId(transactionId).map(this::toDomain);
    }

    private PaymentJpaEntity toEntity(Payment payment) {
        return new PaymentJpaEntity(
            payment.getId(),
            payment.getOrderId(),
            payment.getAmountCents(),
            payment.getCurrency(),
            payment.getPaymentMethod(),
            payment.getStatus(),
            payment.getTransactionId(),
            payment.getCreatedAt()
        );
    }

    private Payment toDomain(PaymentJpaEntity entity) {
        return new Payment(
            entity.getId(),
            entity.getOrderId(),
            entity.getAmountCents(),
            entity.getCurrency(),
            entity.getPaymentMethod(),
            entity.getStatus(),
            entity.getTransactionId(),
            entity.getCreatedAt()
        );
    }
}