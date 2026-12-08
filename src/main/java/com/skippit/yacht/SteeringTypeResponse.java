package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SteeringTypeResponse(Long id, String name) {
    public static SteeringTypeResponse from(SteeringType steeringType) {
        if (steeringType == null) return null;
        return new SteeringTypeResponse(steeringType.getId(), steeringType.getName().get(Locale.ENGLISH));
    }
}
