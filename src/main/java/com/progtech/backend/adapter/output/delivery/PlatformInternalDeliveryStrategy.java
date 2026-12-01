package com.progtech.backend.adapter.output.delivery;

import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.springframework.stereotype.Component;

@Component("platformInternalDelivery")
public class PlatformInternalDeliveryStrategy implements DeliveryStrategy {

    @Override
    public String getProviderName() {
        return "PLATFORM_INTERNAL";
    }

    @Override
    public long calculateFee(String destinationAddress) {
        // Taxa padrão gerida pela ProgTech Store (ex: Maputo/Matola)
        return 15000L; // 150,00 MT
    }

    @Override
    public void dispatchOrder(Long orderId, String deliveryAddress) {
        System.out.println("[Platform Internal] Encomenda " + orderId + " atribuída à frota de entregas da ProgTech Store.");
    }
}