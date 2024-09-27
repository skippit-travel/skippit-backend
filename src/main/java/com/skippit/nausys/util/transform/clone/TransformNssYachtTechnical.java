package com.skippit.nausys.util.transform.clone;

import com.skippit.model.base.Status;
import com.skippit.nausys.dto.NAUSYS_RestSailType;
import com.skippit.nausys.dto.NAUSYS_RestSteeringType;
import com.skippit.nausys.model.NssSailType;
import com.skippit.nausys.model.NssSteeringType;
import com.skippit.nausys.util.transform.TransformTranslation;

public class TransformNssYachtTechnical {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformNssYachtTechnical() {}

    public static NssSailType getSailType(Long id) {
        return NssSailType.builder()
                .nausysId(id)
                .build();
    }

    public static NssSteeringType getSteeringType(Long id) {
        return NssSteeringType.builder()
                .nausysId(id)
                .build();
    }

    public static NssSailType fromNausys(NAUSYS_RestSailType dto) {
        return NssSailType.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static NssSteeringType fromNausys(NAUSYS_RestSteeringType dto) {
        return NssSteeringType.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }
}
