package com.valencia.dataspaces.ports.outbound;

import com.valencia.dataspaces.domain.models.VehicleType;

public interface CarbonCalculatorPort {
    double calculateEmissionsKg(double distanceKm, VehicleType vehicleType);

    double emissionFactorGramsPerKm(VehicleType vehicleType);
}
