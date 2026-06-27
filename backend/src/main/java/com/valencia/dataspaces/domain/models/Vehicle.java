package com.valencia.dataspaces.domain.models;

public record Vehicle(
        String id,
        String operatorId,
        VehicleType type,
        double capacityKg,
        double capacityM3,
        double emissionFactorGramsPerKm,
        String anonymizedPlateHash
) {
}
