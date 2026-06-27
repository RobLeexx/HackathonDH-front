package com.valencia.dataspaces.adapters.outbound;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import com.valencia.dataspaces.domain.models.DeliveryOrder;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.LoadingZone;
import com.valencia.dataspaces.domain.models.RoutePlan;
import com.valencia.dataspaces.domain.models.RouteStop;
import com.valencia.dataspaces.domain.models.ScenarioType;
import com.valencia.dataspaces.domain.models.Vehicle;
import com.valencia.dataspaces.ports.outbound.CarbonCalculatorPort;
import com.valencia.dataspaces.ports.outbound.RouteOptimizerPort;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class RouteHeuristicOptimizerAdapter implements RouteOptimizerPort {

    private static final String SHARED_OPERATOR_ID = "dataspace-shared-routing";

    private final CarbonCalculatorPort carbonCalculatorPort;

    public RouteHeuristicOptimizerAdapter(CarbonCalculatorPort carbonCalculatorPort) {
        this.carbonCalculatorPort = carbonCalculatorPort;
    }

    @Override
    public List<RoutePlan> buildCurrentRoutes(DemoScenario scenario) {
        Map<String, List<DeliveryOrder>> ordersByOperator = scenario.deliveries().stream()
                .collect(Collectors.groupingBy(DeliveryOrder::operatorId));

        return ordersByOperator.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Vehicle vehicle = scenario.vehicles().stream()
                            .filter(candidate -> Objects.equals(candidate.operatorId(), entry.getKey()))
                            .findFirst()
                            .orElseGet(() -> scenario.vehicles().getFirst());
                    return buildRoute(
                            "current-" + shortId(entry.getKey()),
                            ScenarioType.CURRENT,
                            entry.getKey(),
                            vehicle,
                            entry.getValue(),
                            scenario.loadingZones()
                    );
                })
                .toList();
    }

    @Override
    public List<RoutePlan> optimize(DemoScenario scenario) {
        List<DeliveryOrder> centralOrders = scenario.deliveries().stream()
                .filter(order -> isCentralArea(order.area()))
                .toList();
        List<DeliveryOrder> urbanOrders = scenario.deliveries().stream()
                .filter(order -> !isCentralArea(order.area()))
                .toList();

        List<RoutePlan> optimized = new ArrayList<>();
        if (!centralOrders.isEmpty()) {
            Vehicle microMobilityVehicle = selectLowestEmissionVehicle(centralOrders, scenario.vehicles())
                    .orElseGet(() -> scenario.vehicles().getFirst());
            optimized.add(buildRoute(
                    "optimized-centro-cero-emisiones",
                    ScenarioType.OPTIMIZED,
                    SHARED_OPERATOR_ID,
                    microMobilityVehicle,
                    centralOrders,
                    scenario.loadingZones()
            ));
        }
        if (!urbanOrders.isEmpty()) {
            Vehicle urbanVehicle = selectLowestEmissionVehicle(urbanOrders, scenario.vehicles())
                    .orElseGet(() -> scenario.vehicles().getFirst());
            optimized.add(buildRoute(
                    "optimized-urbano-consolidado",
                    ScenarioType.OPTIMIZED,
                    SHARED_OPERATOR_ID,
                    urbanVehicle,
                    urbanOrders,
                    scenario.loadingZones()
            ));
        }
        return optimized;
    }

    @Override
    public CarbonEmissionSummary summarize(List<RoutePlan> currentRoutes, List<RoutePlan> optimizedRoutes) {
        double currentKm = currentRoutes.stream().mapToDouble(RoutePlan::totalDistanceKm).sum();
        double optimizedKm = optimizedRoutes.stream().mapToDouble(RoutePlan::totalDistanceKm).sum();
        double currentCo2 = currentRoutes.stream().mapToDouble(RoutePlan::totalEmissionsKg).sum();
        double optimizedCo2 = optimizedRoutes.stream().mapToDouble(RoutePlan::totalEmissionsKg).sum();
        double savedCo2 = Math.max(0.0, currentCo2 - optimizedCo2);
        double savingPercentage = currentCo2 == 0.0 ? 0.0 : (savedCo2 / currentCo2) * 100.0;
        int reducedVehicles = Math.max(0, currentRoutes.size() - optimizedRoutes.size());

        return new CarbonEmissionSummary(
                round(currentKm),
                round(optimizedKm),
                round(currentCo2),
                round(optimizedCo2),
                round(savedCo2),
                round(savingPercentage),
                reducedVehicles
        );
    }

    private Optional<Vehicle> selectLowestEmissionVehicle(List<DeliveryOrder> orders, List<Vehicle> vehicles) {
        double totalWeight = orders.stream().mapToDouble(DeliveryOrder::weightKg).sum();
        double totalVolume = orders.stream().mapToDouble(DeliveryOrder::volumeM3).sum();

        return vehicles.stream()
                .filter(vehicle -> vehicle.capacityKg() >= totalWeight && vehicle.capacityM3() >= totalVolume)
                .sorted(Comparator
                        .comparingDouble((Vehicle vehicle) -> carbonCalculatorPort.emissionFactorGramsPerKm(vehicle.type()))
                        .thenComparingDouble(Vehicle::capacityKg))
                .findFirst();
    }

    private RoutePlan buildRoute(
            String id,
            ScenarioType scenarioType,
            String operatorId,
            Vehicle vehicle,
            List<DeliveryOrder> orders,
            List<LoadingZone> loadingZones
    ) {
        List<DeliveryOrder> remaining = new ArrayList<>(orders.stream()
                .sorted(Comparator.comparing(DeliveryOrder::id))
                .toList());
        LoadingZone startZone = nearestZoneToOrders(remaining, loadingZones);
        List<RouteStop> stops = new ArrayList<>();
        double distanceKm = 0.0;
        double currentLat = startZone.latitude();
        double currentLon = startZone.longitude();
        int sequence = 1;

        while (!remaining.isEmpty()) {
            DeliveryOrder next = nearestOrder(currentLat, currentLon, remaining);
            distanceKm += haversineKm(currentLat, currentLon, next.latitude(), next.longitude());
            stops.add(new RouteStop(
                    next.id(),
                    sequence++,
                    next.address(),
                    next.area(),
                    next.latitude(),
                    next.longitude(),
                    startZone.id()
            ));
            currentLat = next.latitude();
            currentLon = next.longitude();
            remaining.remove(next);
        }

        distanceKm += haversineKm(currentLat, currentLon, startZone.latitude(), startZone.longitude());
        double roundedDistance = round(distanceKm);
        return new RoutePlan(
                id,
                scenarioType,
                operatorId,
                vehicle.id(),
                vehicle.type(),
                stops,
                roundedDistance,
                carbonCalculatorPort.calculateEmissionsKg(roundedDistance, vehicle.type())
        );
    }

    private LoadingZone nearestZoneToOrders(List<DeliveryOrder> orders, List<LoadingZone> loadingZones) {
        if (loadingZones.isEmpty()) {
            return new LoadingZone("virtual-zone", "Zona virtual", "Valencia", 39.4699, -0.3763, 1, 0, "09:00-18:00");
        }
        double centroidLat = orders.stream().mapToDouble(DeliveryOrder::latitude).average().orElse(39.4699);
        double centroidLon = orders.stream().mapToDouble(DeliveryOrder::longitude).average().orElse(-0.3763);
        return loadingZones.stream()
                .min(Comparator.comparingDouble(zone -> haversineKm(centroidLat, centroidLon, zone.latitude(), zone.longitude())))
                .orElse(loadingZones.getFirst());
    }

    private DeliveryOrder nearestOrder(double latitude, double longitude, List<DeliveryOrder> candidates) {
        return candidates.stream()
                .min(Comparator.comparingDouble(order -> haversineKm(latitude, longitude, order.latitude(), order.longitude())))
                .orElseThrow();
    }

    private boolean isCentralArea(String area) {
        String normalized = Normalizer.normalize(area == null ? "" : area, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
        return normalized.contains("ciutat vella")
                || normalized.contains("carmen")
                || normalized.contains("eixample")
                || normalized.contains("ruzafa")
                || normalized.contains("russafa")
                || normalized.contains("mercat");
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c * 1.28;
    }

    private String shortId(String value) {
        return value.length() <= 12 ? value : value.substring(value.length() - 12);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
