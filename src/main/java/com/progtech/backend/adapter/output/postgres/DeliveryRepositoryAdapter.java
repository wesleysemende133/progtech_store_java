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

    private DeliveryJpaEntity toJpaEntity(Delivery delivery) {
        return new DeliveryJpaEntity(
                delivery.getId(),
                delivery.getOrderId(),
                delivery.getDeliveryAddress(),
                delivery.getPickupLatitude(),   // Mapeia latitude de recolha para o JPA
                delivery.getPickupLongitude(),  // Mapeia longitude de recolha para o JPA
                delivery.getDeliveryLatitude(), // Mapeia latitude de entrega para o JPA
                delivery.getDeliveryLongitude(),// Mapeia longitude de entrega para o JPA
                delivery.getShippingFeeCents(),
                delivery.getStatus(),
                delivery.getCreatedAt()
        );
    }

    private Delivery toDomain(DeliveryJpaEntity entity) {
        return new Delivery(
                entity.getId(),
                entity.getOrderId(),
                entity.getDeliveryAddress(),
                entity.getPickupLatitude(),   // Recupera latitude de recolha do JPA
                entity.getPickupLongitude(),  // Recupera longitude de recolha do JPA
                entity.getDeliveryLatitude(), // Recupera latitude de entrega do JPA
                entity.getDeliveryLongitude(),// Recupera longitude de entrega do JPA
                entity.getShippingFeeCents(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }

    @Override
    public Optional<Delivery> findByOrderId(Long orderId) {
        return repository.findByOrderId(orderId).map(this::toDomain);
    }
}