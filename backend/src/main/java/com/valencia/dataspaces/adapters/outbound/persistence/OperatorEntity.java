package com.valencia.dataspaces.adapters.outbound.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "operators")
public class OperatorEntity {
    @Id
    private String id;
    private String displayName;
    private String businessType;
    private String anonymizedExternalId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getAnonymizedExternalId() {
        return anonymizedExternalId;
    }

    public void setAnonymizedExternalId(String anonymizedExternalId) {
        this.anonymizedExternalId = anonymizedExternalId;
    }
}
