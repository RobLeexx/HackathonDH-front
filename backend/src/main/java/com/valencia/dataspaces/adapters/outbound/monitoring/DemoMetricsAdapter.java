package com.valencia.dataspaces.adapters.outbound.monitoring;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Component;

@Component
public class DemoMetricsAdapter {

    private final Counter deliveriesIngested;
    private final Counter routesOptimized;
    private final Counter vehiclesReduced;
    private final AtomicLong groqLatencyMs = new AtomicLong();
    private final AtomicLong aliaLatencyMs = new AtomicLong();
    private final AtomicReference<Double> carbonSavedKg = new AtomicReference<>(0.0);

    public DemoMetricsAdapter(MeterRegistry meterRegistry) {
        this.deliveriesIngested = Counter.builder("deliveries_ingested_total")
                .description("Delivery ingestion requests accepted by the demo data space.")
                .register(meterRegistry);
        this.routesOptimized = Counter.builder("routes_optimized_total")
                .description("Route optimization executions.")
                .register(meterRegistry);
        this.vehiclesReduced = Counter.builder("vehicles_reduced")
                .description("Total number of vehicles reduced by optimization executions.")
                .register(meterRegistry);
        Gauge.builder("ai_groq_latency_ms", groqLatencyMs, AtomicLong::get)
                .description("Latest Groq adapter latency in milliseconds.")
                .register(meterRegistry);
        Gauge.builder("ai_alia_latency_ms", aliaLatencyMs, AtomicLong::get)
                .description("Latest Hugging Face ALIA adapter latency in milliseconds.")
                .register(meterRegistry);
        Gauge.builder("carbon_saved_kg", carbonSavedKg, AtomicReference::get)
                .description("Latest calculated carbon saving in kilograms.")
                .register(meterRegistry);
    }

    public void recordDeliveryIngested() {
        deliveriesIngested.increment();
    }

    public void recordRoutesOptimized(CarbonEmissionSummary summary) {
        routesOptimized.increment();
        carbonSavedKg.set(summary.savedCo2Kg());
        if (summary.reducedVehicles() > 0) {
            vehiclesReduced.increment(summary.reducedVehicles());
        }
    }

    public void recordGroqLatency(long latencyMs) {
        groqLatencyMs.set(latencyMs);
    }

    public void recordAliaLatency(long latencyMs) {
        aliaLatencyMs.set(latencyMs);
    }
}
