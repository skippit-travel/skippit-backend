package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.yacht.SailTypeDto;
import com.tnt.skipper.dto.product.yacht.SteeringTypeDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.yacht.SailType;
import com.tnt.skipper.model.product.yacht.SteeringType;
import com.tnt.skipper.nausys.dto.NAUSYS_RestSailType;
import com.tnt.skipper.nausys.dto.NAUSYS_RestSteeringType;

public class TransformYachtTechnical {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYachtTechnical() {}

    public static SailType getSailType(Long id) {
        return SailType.builder()
                .nausysId(id)
                .build();
    }

    public static SteeringType getSteeringType(Long id) {
        return SteeringType.builder()
                .nausysId(id)
                .build();
    }

    public static SailType fromNausys(NAUSYS_RestSailType dto) {
        return SailType.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static SteeringType fromNausys(NAUSYS_RestSteeringType dto) {
        return SteeringType.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static SailTypeDto toDto(SailType sailType) {
        if (sailType == null) return null;
        return SailTypeDto.builder()
                .id(sailType.getId())
                .name(sailType.getName().getTextEN())
                .build();
    }

    public static SteeringTypeDto toDto(SteeringType steeringType) {
        if (steeringType == null) return null;
        return SteeringTypeDto.builder()
                .id(steeringType.getId())
                .name(steeringType.getName().getTextEN())
                .build();
    }
}
