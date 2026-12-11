package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LocationResponse(
        @NotNull Long id,
        String code,
        @NotNull String name,
        Float latitude,
        Float longitude,
        RegionResponse region
) {
    public static LocationResponse from(Location location, Locale locale) {
        if (location == null) return null;
        return new LocationResponse(
                location.getId(),
                location.getCode(),
                location.getName() != null ? location.getName().get(locale) : null,
                location.getLatitude(),
                location.getLongitude(),
                RegionResponse.from(location.getRegion(), locale)
        );
    }
}
