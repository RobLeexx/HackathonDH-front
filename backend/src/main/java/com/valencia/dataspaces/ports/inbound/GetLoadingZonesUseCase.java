package com.valencia.dataspaces.ports.inbound;

import com.valencia.dataspaces.domain.models.LoadingZone;
import java.util.List;

public interface GetLoadingZonesUseCase {
    List<LoadingZone> getLoadingZones();
}
