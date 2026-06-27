package com.valencia.dataspaces.ports.inbound;

import com.valencia.dataspaces.domain.models.RoutePlan;
import java.util.List;

public interface OptimizeLastMileRoutesUseCase {
    List<RoutePlan> optimizeRoutes();
}
