package com.valencia.dataspaces.domain.models;

import java.time.Instant;

public record DataSpaceRecord(
        String id,
        String recordType,
        String providerHash,
        String semanticPayload,
        Instant createdAt
) {
}
