package com.progtech.backend.core.service.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progtech.backend.core.port.output.DistanceCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Primary
public class OsrmDistanceCalculator implements DistanceCalculator {

    private static final Logger log = LoggerFactory.getLogger(OsrmDistanceCalculator.class);
    private static final String OSRM_URL = "https://router.project-osrm.org/route/v1/driving/%s,%s;%s,%s?overview=false";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final HaversineDistanceCalculator fallback;

    public OsrmDistanceCalculator(HaversineDistanceCalculator fallback) {
        // Configurar timeout para evitar bloqueios longos
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 5 segundos para conectar
        factory.setReadTimeout(5000);    // 5 segundos para ler a resposta

        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
        this.fallback = fallback;
    }

    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        try {
            String url = String.format(OSRM_URL, lon1, lat1, lon2, lat2);
            log.info("A chamar OSRM: {}", url);

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("routes") && root.get("routes").isArray() && root.get("routes").size() > 0) {
                double distanceMeters = root.get("routes").get(0).get("distance").asDouble();
                double distanceKm = distanceMeters / 1000.0;
                log.info("OSRM devolveu distância real: {} km", distanceKm);
                return distanceKm;
            }
            log.warn("OSRM não devolveu rotas. A usar fallback Haversine.");
        } catch (Exception e) {
            log.warn("Erro ao chamar OSRM ({}). A usar fallback Haversine.", e.getMessage());
        }

        // Fallback: Haversine
        double haversine = fallback.calculateDistance(lat1, lon1, lat2, lon2);
        log.info("Fallback Haversine devolveu: {} km", haversine);
        return haversine;
    }
}
