package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Delivery;
import java.util.List;

public interface ListDeliveriesUseCase {
    List<Delivery> listAvailableDeliveries(double courierLat, double courierLng, double radiusKm);
    List<Delivery> listDispatchedDeliveries();
    List<Delivery> listHistoryDeliveries();
}
