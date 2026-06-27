package com.valencia.dataspaces.adapters.outbound.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicles")
public class VehicleEntity {
    @Id
    private String id;
    private String operatorId;
    private String type;
    private double capacityKg;
    private double capacityM3;
    private double emissionFactorGramsPerKm;
    private String anonymizedPlateHash;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getCapacityKg() {
        return capacityKg;
    }

    public void setCapacityKg(double capacityKg) {
        this.capacityKg = capacityKg;
    }

    public double getCapacityM3() {
        return capacityM3;
    }

    public void setCapacityM3(double capacityM3) {
        this.capacityM3 = capacityM3;
    }

    public double getEmissionFactorGramsPerKm() {
        return emissionFactorGramsPerKm;
    }

    public void setEmissionFactorGramsPerKm(double emissionFactorGramsPerKm) {
        this.emissionFactorGramsPerKm = emissionFactorGramsPerKm;
    }

    public String getAnonymizedPlateHash() {
        return anonymizedPlateHash;
    }

    public void setAnonymizedPlateHash(String anonymizedPlateHash) {
        this.anonymizedPlateHash = anonymizedPlateHash;
    }
}
