package com.crowdwatch.barm.domain.models.enums;

import java.util.Arrays;

public enum BusStatus {
    IN_SERVICE("En servicio"),
    OUT_OF_SERVICE("Fuera de servicio"),
    AVAILABLE("Disponible");
    private final String name;
    private BusStatus(String name) {
        this.name = name;
    }
    public static BusStatus fromName(String name) {
        return Arrays.stream(values())
            .filter(busStatus -> busStatus.toString().equals(name))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Value " + name + " is not a valid BusStatus enum value"
            ));
    }
    @Override
    public String toString() {
        return name;
    }
}
