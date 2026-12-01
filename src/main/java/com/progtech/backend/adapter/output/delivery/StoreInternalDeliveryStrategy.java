package com.progtech.backend.adapter.output.delivery;

import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.springframework.stereotype.Component;

@Component("storeInternalDelivery")
public class StoreInternalDeliveryStrategy implements DeliveryStrategy {

    @Override
    public String getProviderName() {
        return "STORE_INTERNAL";
    }

    @Override
    public long calculateFee(String destinationAddress) {
        // Taxa definida pelo próprio vendedor/loja
        return 10000L; // 100,00 MT
    }

    @Override
    public void dispatchOrder(Long orderId, String deliveryAddress) {
        System.out.println("[Store Internal] Encomenda " + orderId + " encaminhada para entrega própria da loja.");
    }
}