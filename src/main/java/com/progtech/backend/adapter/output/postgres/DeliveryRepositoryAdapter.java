package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.DeliveryJpaEntity;
import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class DeliveryRepositoryAdapter implements DeliveryRepositoryPort {

    private final SpringDataDeliveryRepository repository;

    public DeliveryRepositoryAdapter(SpringDataDeliveryRepository repository) {
        this.repository = repository;
    }

    @Override
    public Delivery save(Delivery delivery) {
        return toDomain(repository.save(toJpa(delivery)));
    }

    @Override
    public Optional<Delivery> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Delivery> findByOrderId(Long orderId) {
        return repository.findByOrderId(orderId).map(this::toDomain);
    }

    @Override
    public List<Delivery> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Delivery> findByStatus(Delivery.Status status) {
        return repository.findByStatus(status.name()).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Delivery> findByCourierId(Long courierId) {
        return repository.findByCourierId(courierId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Delivery> findByCourierIdAndStatus(Long courierId, Delivery.Status status) {
        return repository.findByCourierIdAndStatus(courierId, status.name()).stream()
                .map(this::toDomain).collect(Collectors.toList());
    }

    private DeliveryJpaEntity toJpa(Delivery d) {
        return new DeliveryJpaEntity(
                d.getId(), d.getOrderId(), d.getCourierId(), d.getDeliveryAddress(),
                d.getPickupLatitude(), d.getPickupLongitude(),
                d.getDeliveryLatitude(), d.getDeliveryLongitude(),
                d.getShippingFeeCents(), d.getCourierEarningsCents(),
                d.getStatus().name(), d.getCreatedAt(), d.getDeliveredAt()
        );
    }

    private Delivery toDomain(DeliveryJpaEntity e) {
        return new Delivery(
                e.getId(), e.getOrderId(), e.getCourierId(), e.getDeliveryAddress(),
                e.getPickupLatitude(), e.getPickupLongitude(),
                e.getDeliveryLatitude(), e.getDeliveryLongitude(),
                e.getShippingFeeCents(), e.getCourierEarningsCents(),
                Delivery.Status.valueOf(e.getStatus()), e.getCreatedAt(), e.getDeliveredAt()
        );
    }
}
