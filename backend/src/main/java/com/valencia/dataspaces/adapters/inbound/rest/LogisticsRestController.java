package com.valencia.dataspaces.adapters.inbound.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.valencia.dataspaces.adapters.outbound.monitoring.DemoMetricsAdapter;
import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.LoadingZone;
import com.valencia.dataspaces.domain.models.RoutePlan;
import com.valencia.dataspaces.ports.inbound.GetDemoScenarioUseCase;
import com.valencia.dataspaces.ports.inbound.GetLoadingZonesUseCase;
import com.valencia.dataspaces.ports.inbound.GetScenarioMetricsUseCase;
import com.valencia.dataspaces.ports.inbound.IngestDeliveryFlowUseCase;
import com.valencia.dataspaces.ports.inbound.OptimizeLastMileRoutesUseCase;
import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LogisticsRestController {

    private final GetDemoScenarioUseCase getDemoScenarioUseCase;
    private final IngestDeliveryFlowUseCase ingestDeliveryFlowUseCase;
    private final OptimizeLastMileRoutesUseCase optimizeLastMileRoutesUseCase;
    private final GetScenarioMetricsUseCase getScenarioMetricsUseCase;
    private final GetLoadingZonesUseCase getLoadingZonesUseCase;
    private final DemoMetricsAdapter metricsAdapter;
    private final ObjectMapper objectMapper;

    public LogisticsRestController(
            GetDemoScenarioUseCase getDemoScenarioUseCase,
            IngestDeliveryFlowUseCase ingestDeliveryFlowUseCase,
            OptimizeLastMileRoutesUseCase optimizeLastMileRoutesUseCase,
            GetScenarioMetricsUseCase getScenarioMetricsUseCase,
            GetLoadingZonesUseCase getLoadingZonesUseCase,
            DemoMetricsAdapter metricsAdapter,
            ObjectMapper objectMapper
    ) {
        this.getDemoScenarioUseCase = getDemoScenarioUseCase;
        this.ingestDeliveryFlowUseCase = ingestDeliveryFlowUseCase;
        this.optimizeLastMileRoutesUseCase = optimizeLastMileRoutesUseCase;
        this.getScenarioMetricsUseCase = getScenarioMetricsUseCase;
        this.getLoadingZonesUseCase = getLoadingZonesUseCase;
        this.metricsAdapter = metricsAdapter;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("UP", "valencia-dataspaces-hub", Instant.now());
    }

    @GetMapping("/demo/scenario")
    public DemoScenario demoScenario() {
        return getDemoScenarioUseCase.getDemoScenario();
    }

    @PostMapping("/deliveries/ingest")
    public DemoScenario ingestDeliveries(@RequestBody JsonNode payload) throws Exception {
        DemoScenario scenario = ingestDeliveryFlowUseCase.ingestRawDeliveryFlow(objectMapper.writeValueAsString(payload));
        metricsAdapter.recordDeliveryIngested();
        return scenario;
    }

    @PostMapping("/routes/optimize")
    public OptimizationResponse optimizeRoutes() {
        List<RoutePlan> routes = optimizeLastMileRoutesUseCase.optimizeRoutes();
        CarbonEmissionSummary summary = getScenarioMetricsUseCase.getScenarioMetrics();
        metricsAdapter.recordRoutesOptimized(summary);
        return new OptimizationResponse(routes, summary);
    }

    @GetMapping("/routes/current")
    public List<RoutePlan> currentRoutes() {
        return getDemoScenarioUseCase.getDemoScenario().currentRoutes();
    }

    @GetMapping("/routes/optimized")
    public List<RoutePlan> optimizedRoutes() {
        return getDemoScenarioUseCase.getDemoScenario().optimizedRoutes();
    }

    @GetMapping("/loading-zones")
    public List<LoadingZone> loadingZones() {
        return getLoadingZonesUseCase.getLoadingZones();
    }

    @GetMapping("/metrics/summary")
    public CarbonEmissionSummary metricsSummary() {
        return getScenarioMetricsUseCase.getScenarioMetrics();
    }
}
