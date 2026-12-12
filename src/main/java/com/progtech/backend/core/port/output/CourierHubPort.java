package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.CourierHub;
import java.util.List;
import java.util.Optional;

public interface CourierHubPort {
    List<CourierHub> findAll();
    Optional<CourierHub> findById(String id);
}
