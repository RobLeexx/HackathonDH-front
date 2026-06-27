package com.valencia.dataspaces.ports.inbound;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;

public interface GetScenarioMetricsUseCase {
    CarbonEmissionSummary getScenarioMetrics();
}
