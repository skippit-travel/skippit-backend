package com.skippit.transform.product.yacht;

import com.skippit.dto.product.yacht.SailTypeDto;
import com.skippit.dto.product.yacht.SteeringTypeDto;
import com.skippit.model.product.yacht.SailType;
import com.skippit.model.product.yacht.SteeringType;

import java.util.Locale;

public class TransformYachtTechnical {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYachtTechnical() {}

    public static SailTypeDto toDto(SailType sailType) {
        if (sailType == null) return null;
        return SailTypeDto.builder()
                .id(sailType.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(sailType.getName().get(Locale.ENGLISH))
                .build();
    }

    public static SteeringTypeDto toDto(SteeringType steeringType) {
        if (steeringType == null) return null;
        return SteeringTypeDto.builder()
                .id(steeringType.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(steeringType.getName().get(Locale.ENGLISH))
                .build();
    }
}
