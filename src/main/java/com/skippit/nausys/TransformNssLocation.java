package com.skippit.nausys;

import com.skippit.common.Status;
import com.skippit.nausys.dto.NAUSYS_RestLocation;

public class TransformNssLocation {
    private TransformNssLocation() {}

    public static NssLocation fromNausys(NAUSYS_RestLocation dto) {
        return NssLocation.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .latitude(dto.getLat())
                .longitude(dto.getLon())
                .build();
    }
}
