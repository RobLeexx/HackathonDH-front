package com.valencia.dataspaces.adapters.outbound.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "data_space_records")
public class DataSpaceRecordEntity {
    @Id
    private String id;
    private String recordType;
    private String providerHash;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String semanticPayload;
    private Instant createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public String getProviderHash() {
        return providerHash;
    }

    public void setProviderHash(String providerHash) {
        this.providerHash = providerHash;
    }

    public String getSemanticPayload() {
        return semanticPayload;
    }

    public void setSemanticPayload(String semanticPayload) {
        this.semanticPayload = semanticPayload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
