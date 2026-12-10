package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.OrderJpaEntity;
import com.progtech.backend.adapter.output.postgres.entity.OrderItemJpaEntity;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final SpringDataOrderRepository repository;

    public OrderRepositoryAdapter(SpringDataOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = toJpaEntity(order);
        OrderJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private OrderJpaEntity toJpaEntity(Order order) {
        var itemEntities = order.getItems().stream()
                .map(item -> new OrderItemJpaEntity(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getUnitPriceCents(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        return new OrderJpaEntity(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getDeliveryAddress(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                order.getTotalAmountCents(),
                order.getCurrency(),
                order.getCreatedAt(),
                itemEntities
        );
    }

    private Order toDomain(OrderJpaEntity entity) {
        var domainItems = entity.getItems().stream()
                .map(item -> new OrderItem(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getUnitPriceCents(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        return new Order(
                entity.getId(),
                entity.getCustomerId(),
                domainItems,
                entity.getDeliveryAddress(),
                entity.getDeliveryLatitude(),
                entity.getDeliveryLongitude(),
                entity.getStatus(),
                entity.getTotalAmountCents(),
                entity.getCreatedAt()
        );
    }
}
