package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.DeliveryJpaEntity;
import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DeliveryRepositoryAdapter implements DeliveryRepositoryPort {

    private final SpringDataDeliveryRepository repository;

    public DeliveryRepositoryAdapter(SpringDataDeliveryRepository repository) {
        this.repository = repository;
    }

    @Override
    public Delivery save(Delivery delivery) {
        DeliveryJpaEntity entity = toJpaEntity(delivery);
        DeliveryJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Delivery> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Delivery> findByOrderId(Long orderId) {
        return repository.findByOrderId(orderId).map(this::toDomain);
    }

    private DeliveryJpaEntity toJpaEntity(Delivery d) {
        return new DeliveryJpaEntity(
            d.getId(),
            d.getOrderId(),
            d.getDeliveryAddress(),
            d.getShippingFeeCents(),
            d.getStatus(),
            d.getUpdatedAt()
        );
    }

    private Delivery toDomain(DeliveryJpaEntity e) {
        return new Delivery(
            e.getId(),
            e.getOrderId(),
            e.getDeliveryAddress(),
            e.getShippingFeeCents(),
            e.getStatus(),
            e.getUpdatedAt()
        );
    }
}