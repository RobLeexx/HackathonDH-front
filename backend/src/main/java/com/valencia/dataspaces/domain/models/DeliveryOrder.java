package com.valencia.dataspaces.domain.models;

public record DeliveryOrder(
        String id,
        String operatorId,
        String anonymizedDriverId,
        String address,
        String area,
        double latitude,
        double longitude,
        double weightKg,
        double volumeM3,
        VehicleType requiredVehicleType,
        OrderStatus status
) {
}
