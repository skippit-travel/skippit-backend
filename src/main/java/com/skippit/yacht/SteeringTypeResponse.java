package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SteeringTypeResponse(@NotNull Long id, String name) {
    public static SteeringTypeResponse from(SteeringType steeringType, Locale locale) {
        if (steeringType == null) return null;
        return new SteeringTypeResponse(steeringType.getId(), steeringType.getName().get(locale));
    }
}
