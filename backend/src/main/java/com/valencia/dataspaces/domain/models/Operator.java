package com.valencia.dataspaces.domain.models;

public record Operator(
        String id,
        String displayName,
        String businessType,
        String anonymizedExternalId
) {
}
