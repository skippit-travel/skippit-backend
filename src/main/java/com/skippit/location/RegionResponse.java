package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record RegionResponse(@NotNull Long id, String code, @NotNull String name, @NotNull CountryResponse country) {
    public static RegionResponse from(Region region, Locale locale) {
        if (region == null) return null;
        return new RegionResponse(
                region.getId(),
                region.getCode(),
                region.getName() != null ? region.getName().get(locale) : null,
                CountryResponse.from(region.getCountry(), locale)
        );
    }
}
