package com.valencia.dataspaces.domain.models;

public record CarbonEmissionSummary(
        double currentKm,
        double optimizedKm,
        double currentCo2Kg,
        double optimizedCo2Kg,
        double savedCo2Kg,
        double savingPercentage,
        int reducedVehicles
) {
}
