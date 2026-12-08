package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.yacht.SteeringType;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SteeringTypeResponse(Long id, String name) {
    public static SteeringTypeResponse from(SteeringType steeringType) {
        if (steeringType == null) return null;
        return new SteeringTypeResponse(steeringType.getId(), steeringType.getName().get(Locale.ENGLISH));
    }
}
