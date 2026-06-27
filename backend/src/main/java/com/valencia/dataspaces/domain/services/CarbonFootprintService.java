package com.valencia.dataspaces.domain.services;

import com.valencia.dataspaces.domain.models.VehicleType;
import com.valencia.dataspaces.ports.outbound.CarbonCalculatorPort;

public class CarbonFootprintService implements CarbonCalculatorPort {

    @Override
    public double calculateEmissionsKg(double distanceKm, VehicleType vehicleType) {
        return round(distanceKm * emissionFactorGramsPerKm(vehicleType) / 1000.0);
    }

    @Override
    public double emissionFactorGramsPerKm(VehicleType vehicleType) {
        return switch (vehicleType) {
            case DIESEL_VAN -> 180.8;
            case ELECTRIC_VAN, CARGO_BIKE, WALKING -> 0.0;
        };
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
