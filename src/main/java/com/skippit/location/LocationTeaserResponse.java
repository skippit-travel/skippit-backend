package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LocationTeaserResponse(@NotNull Long id, String code, @NotNull String name) {
    public static LocationTeaserResponse from(Location location, Locale locale) {
        return new LocationTeaserResponse(
                location.getId(),
                location.getCode(),
                location.getName() != null ? location.getName().get(locale) : null
        );
    }
}
