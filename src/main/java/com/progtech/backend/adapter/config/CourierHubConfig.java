package com.progtech.backend.adapter.config;

import com.progtech.backend.core.port.output.CourierHubPort;
import com.progtech.backend.core.service.CourierHubService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CourierHubConfig {

    @Bean
    public CourierHubService courierHubService(CourierHubPort hubPort) {
        return new CourierHubService(hubPort);
    }
}
