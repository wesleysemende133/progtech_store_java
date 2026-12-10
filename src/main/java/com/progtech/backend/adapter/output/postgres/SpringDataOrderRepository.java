package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, Long> {

    interface OrderDetailsView {
        Long getOrderId();
        Long getCustomerId();
        String getCustomerName();
        String getCustomerEmail();
        String getStatus();
        String getDeliveryAddress();
        Double getDeliveryLatitude();   // Adicionado
        Double getDeliveryLongitude();  // Adicionado
        Long getTotalAmountCents();
        Long getProductId();
        String getProductName();
        Integer getQuantity();
        Long getUnitPriceCents();
        Instant getCreatedAt();
    }

    @Query(value = "SELECT * FROM vw_orders_details", nativeQuery = true)
    List<OrderDetailsView> findAllOrderDetails();
}
