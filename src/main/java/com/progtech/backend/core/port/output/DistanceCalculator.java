package com.progtech.backend.core.port.output;

public interface DistanceCalculator {
    /**
     * Calcula a distância em quilómetros entre dois pontos.
     * @return distância em km, ou -1 se não for possível calcular.
     */
    double calculateDistance(double lat1, double lon1, double lat2, double lon2);
}
