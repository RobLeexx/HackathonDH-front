package com.valencia.dataspaces.domain.models;

import java.util.List;

public record DemoScenario(
        List<Operator> operators,
        List<Vehicle> vehicles,
        List<DeliveryOrder> deliveries,
        List<LoadingZone> loadingZones,
        List<RoutePlan> currentRoutes,
        List<RoutePlan> optimizedRoutes,
        CarbonEmissionSummary metrics
) {
    public DemoScenario {
        operators = List.copyOf(operators);
        vehicles = List.copyOf(vehicles);
        deliveries = List.copyOf(deliveries);
        loadingZones = List.copyOf(loadingZones);
        currentRoutes = List.copyOf(currentRoutes);
        optimizedRoutes = List.copyOf(optimizedRoutes);
    }
}
