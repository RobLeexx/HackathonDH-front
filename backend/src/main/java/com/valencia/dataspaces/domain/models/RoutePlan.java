package com.valencia.dataspaces.domain.models;

import java.util.List;

public record RoutePlan(
        String id,
        ScenarioType scenarioType,
        String operatorId,
        String vehicleId,
        VehicleType vehicleType,
        List<RouteStop> stops,
        double totalDistanceKm,
        double totalEmissionsKg
) {
    public RoutePlan {
        stops = List.copyOf(stops);
    }
}
