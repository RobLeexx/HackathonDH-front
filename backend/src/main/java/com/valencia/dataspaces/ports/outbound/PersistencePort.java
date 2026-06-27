package com.valencia.dataspaces.ports.outbound;

import com.valencia.dataspaces.domain.models.DataSpaceRecord;
import com.valencia.dataspaces.domain.models.DeliveryOrder;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.LoadingZone;
import com.valencia.dataspaces.domain.models.Operator;
import com.valencia.dataspaces.domain.models.RoutePlan;
import com.valencia.dataspaces.domain.models.ScenarioType;
import com.valencia.dataspaces.domain.models.Vehicle;
import java.util.List;

public interface PersistencePort {
    boolean hasDemoData();

    void saveInitialData(
            List<Operator> operators,
            List<Vehicle> vehicles,
            List<DeliveryOrder> deliveries,
            List<LoadingZone> loadingZones
    );

    DemoScenario loadScenario();

    void replaceRoutes(ScenarioType scenarioType, List<RoutePlan> routePlans);

    void saveDataSpaceRecord(DataSpaceRecord record);
}
