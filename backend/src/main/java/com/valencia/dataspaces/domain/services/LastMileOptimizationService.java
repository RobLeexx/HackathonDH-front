package com.valencia.dataspaces.domain.services;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import com.valencia.dataspaces.domain.models.DataSpaceRecord;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.LoadingZone;
import com.valencia.dataspaces.domain.models.RoutePlan;
import com.valencia.dataspaces.domain.models.ScenarioType;
import com.valencia.dataspaces.ports.inbound.GetDemoScenarioUseCase;
import com.valencia.dataspaces.ports.inbound.GetLoadingZonesUseCase;
import com.valencia.dataspaces.ports.inbound.GetScenarioMetricsUseCase;
import com.valencia.dataspaces.ports.inbound.IngestDeliveryFlowUseCase;
import com.valencia.dataspaces.ports.inbound.OptimizeLastMileRoutesUseCase;
import com.valencia.dataspaces.ports.outbound.AliaLegalValidatorPort;
import com.valencia.dataspaces.ports.outbound.PersistencePort;
import com.valencia.dataspaces.ports.outbound.RouteOptimizerPort;
import com.valencia.dataspaces.ports.outbound.SemanticTransmuterPort;
import java.util.List;

public class LastMileOptimizationService implements IngestDeliveryFlowUseCase,
        OptimizeLastMileRoutesUseCase,
        GetScenarioMetricsUseCase,
        GetLoadingZonesUseCase,
        GetDemoScenarioUseCase {

    private final PersistencePort persistencePort;
    private final RouteOptimizerPort routeOptimizerPort;
    private final SemanticTransmuterPort semanticTransmuterPort;
    private final AliaLegalValidatorPort aliaLegalValidatorPort;

    public LastMileOptimizationService(
            PersistencePort persistencePort,
            RouteOptimizerPort routeOptimizerPort,
            SemanticTransmuterPort semanticTransmuterPort,
            AliaLegalValidatorPort aliaLegalValidatorPort
    ) {
        this.persistencePort = persistencePort;
        this.routeOptimizerPort = routeOptimizerPort;
        this.semanticTransmuterPort = semanticTransmuterPort;
        this.aliaLegalValidatorPort = aliaLegalValidatorPort;
    }

    @Override
    public DemoScenario ingestRawDeliveryFlow(String rawJson) {
        DataSpaceRecord semanticRecord = semanticTransmuterPort.transmuteRawPayload(rawJson);
        String redactedPayload = aliaLegalValidatorPort.redactAndValidate(semanticRecord.semanticPayload());
        persistencePort.saveDataSpaceRecord(new DataSpaceRecord(
                semanticRecord.id(),
                semanticRecord.recordType(),
                semanticRecord.providerHash(),
                redactedPayload,
                semanticRecord.createdAt()
        ));
        return getDemoScenario();
    }

    @Override
    public List<RoutePlan> optimizeRoutes() {
        DemoScenario scenario = persistencePort.loadScenario();
        List<RoutePlan> optimizedRoutes = routeOptimizerPort.optimize(scenario);
        persistencePort.replaceRoutes(ScenarioType.OPTIMIZED, optimizedRoutes);
        return optimizedRoutes;
    }

    @Override
    public CarbonEmissionSummary getScenarioMetrics() {
        DemoScenario scenario = persistencePort.loadScenario();
        return routeOptimizerPort.summarize(scenario.currentRoutes(), scenario.optimizedRoutes());
    }

    @Override
    public List<LoadingZone> getLoadingZones() {
        return persistencePort.loadScenario().loadingZones();
    }

    @Override
    public DemoScenario getDemoScenario() {
        DemoScenario scenario = persistencePort.loadScenario();
        CarbonEmissionSummary metrics = routeOptimizerPort.summarize(
                scenario.currentRoutes(),
                scenario.optimizedRoutes()
        );
        return new DemoScenario(
                scenario.operators(),
                scenario.vehicles(),
                scenario.deliveries(),
                scenario.loadingZones(),
                scenario.currentRoutes(),
                scenario.optimizedRoutes(),
                metrics
        );
    }
}
