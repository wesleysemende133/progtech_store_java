package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.CourierHub;
import com.progtech.backend.core.port.input.ListCourierHubsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/delivery/hubs")
public class CourierHubController {

    private final ListCourierHubsUseCase listHubsUseCase;

    public CourierHubController(ListCourierHubsUseCase listHubsUseCase) {
        this.listHubsUseCase = listHubsUseCase;
    }

    @GetMapping
    public ResponseEntity<List<HubDTO>> listHubs() {
        return ResponseEntity.ok(listHubsUseCase.listHubs().stream()
                .map(HubDTO::fromDomain).collect(Collectors.toList()));
    }

    public record HubDTO(String id, String name, double lat, double lng) {
        public static HubDTO fromDomain(CourierHub h) {
            return new HubDTO(h.getId(), h.getName(), h.getLatitude(), h.getLongitude());
        }
    }
}
