package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.CourierHub;
import com.progtech.backend.core.port.input.ListCourierHubsUseCase;
import com.progtech.backend.core.port.output.CourierHubPort;

import java.util.List;

public class CourierHubService implements ListCourierHubsUseCase {

    private final CourierHubPort hubPort;

    public CourierHubService(CourierHubPort hubPort) {
        this.hubPort = hubPort;
    }

    @Override
    public List<CourierHub> listHubs() {
        return hubPort.findAll();
    }
}
