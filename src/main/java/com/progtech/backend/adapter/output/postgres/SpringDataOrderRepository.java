package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant; // <-- Mudança aqui
import java.util.List;

public interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, Long> {

    interface OrderDetailsView {
        Long getOrderId();
        Long getCustomerId();
        String getCustomerName();
        String getCustomerEmail();
        String getStatus();
        String getDeliveryAddress();
        Long getTotalAmountCents();
        Long getProductId();
        String getProductName();
        Integer getQuantity();
        Long getUnitPriceCents();
        Instant getCreatedAt(); // <-- Mudança aqui
    }

    @Query(value = "SELECT * FROM vw_orders_details", nativeQuery = true)
    List<OrderDetailsView> findAllOrderDetails();
}
