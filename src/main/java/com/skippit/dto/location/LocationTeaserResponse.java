package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.location.Location;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LocationTeaserResponse(Long id, String code, String name) {
    public static LocationTeaserResponse from(Location location, Locale locale) {
        return new LocationTeaserResponse(
                location.getId(),
                location.getCode(),
                location.getName() != null ? location.getName().get(locale) : null
        );
    }
}
