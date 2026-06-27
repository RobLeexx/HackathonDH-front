package com.valencia.dataspaces.adapters.inbound.rest;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import com.valencia.dataspaces.domain.models.RoutePlan;
import java.time.Instant;
import java.util.List;

record HealthResponse(String status, String service, Instant timestamp) {
}

record OptimizationResponse(List<RoutePlan> routes, CarbonEmissionSummary metrics) {
}
