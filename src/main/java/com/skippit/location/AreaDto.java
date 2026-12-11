package com.skippit.location;

import com.skippit.common.EntityRef;
import com.skippit.common.Status;

public record AreaDto(
        Status status,
        String code,
        String keywords,
        Boolean isPort,
        Integer order,
        EntityRef areaGroup
) {
}
