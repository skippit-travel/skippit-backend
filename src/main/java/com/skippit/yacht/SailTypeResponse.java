package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SailTypeResponse(@NotNull Long id, String name) {
    public static SailTypeResponse from(SailType sailType, Locale locale) {
        if (sailType == null) return null;
        return new SailTypeResponse(sailType.getId(), sailType.getName().get(locale));
    }
}
