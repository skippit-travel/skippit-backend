package com.skippit.nausys.util.transform;

import com.skippit.model.base.Status;
import com.skippit.nausys.dto.NAUSYS_RestLocation;
import com.skippit.nausys.model.NssLocation;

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
