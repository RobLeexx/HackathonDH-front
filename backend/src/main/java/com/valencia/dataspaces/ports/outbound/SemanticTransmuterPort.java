package com.valencia.dataspaces.ports.outbound;

import com.valencia.dataspaces.domain.models.DataSpaceRecord;

public interface SemanticTransmuterPort {
    DataSpaceRecord transmuteRawPayload(String rawJson);
}
