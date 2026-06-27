package com.valencia.dataspaces.domain.models;

public record LoadingZone(
        String id,
        String name,
        String address,
        double latitude,
        double longitude,
        int capacity,
        int activeReservations,
        String timeWindow
) {
}
