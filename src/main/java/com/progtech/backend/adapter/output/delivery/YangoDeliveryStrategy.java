package com.progtech.backend.adapter.output.delivery;

import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.springframework.stereotype.Component;

@Component("yangoDelivery")
public class YangoDeliveryStrategy implements DeliveryStrategy {

    @Override
    public String getProviderName() {
        return "YANGO";
    }

    @Override
    public long calculateFee(String destinationAddress) {
        // TODO: Integrar API de cálculo de frete da Yango Delivery
        // Valor provisório estimado para testes
        return 25000L; // 250,00 MT
    }

    @Override
    public void dispatchOrder(Long orderId, String deliveryAddress) {
        String destinationAddress = null;
        // TODO: Chamar API REST externa da Yango Delivery para solicitar estafeta
        System.out.println("[TODO - YANGO API] A solicitar recolha Yango para a encomenda " + orderId + " na morada: " + destinationAddress);
    }
}