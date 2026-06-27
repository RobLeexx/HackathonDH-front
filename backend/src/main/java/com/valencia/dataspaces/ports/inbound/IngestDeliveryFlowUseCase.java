package com.valencia.dataspaces.ports.inbound;

import com.valencia.dataspaces.domain.models.DemoScenario;

public interface IngestDeliveryFlowUseCase {
    DemoScenario ingestRawDeliveryFlow(String rawJson);
}
