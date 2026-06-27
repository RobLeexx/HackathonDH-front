package com.valencia.dataspaces.domain.models;

public record RouteStop(
        String orderId,
        int sequence,
        String address,
        String area,
        double latitude,
        double longitude,
        String loadingZoneId
) {
}
