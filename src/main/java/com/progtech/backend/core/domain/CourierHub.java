package com.progtech.backend.core.domain;

public class CourierHub {
    private final String id;
    private final String name;
    private final double latitude;
    private final double longitude;

    public CourierHub(String id, String name, double latitude, double longitude) {
        if (id == null || id.isBlank()) throw new DomainException("Hub ID é obrigatório.");
        if (name == null || name.isBlank()) throw new DomainException("Hub nome é obrigatório.");
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
