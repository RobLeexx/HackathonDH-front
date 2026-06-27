package com.valencia.dataspaces.ports.outbound;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.RoutePlan;
import java.util.List;

public interface RouteOptimizerPort {
    List<RoutePlan> buildCurrentRoutes(DemoScenario scenario);

    List<RoutePlan> optimize(DemoScenario scenario);

    CarbonEmissionSummary summarize(List<RoutePlan> currentRoutes, List<RoutePlan> optimizedRoutes);
}
