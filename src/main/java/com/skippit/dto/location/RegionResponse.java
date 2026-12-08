package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.location.Region;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record RegionResponse(Long id, String code, String name, CountryResponse country) {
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
