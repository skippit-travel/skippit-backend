package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.common.Translation;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminRegionResponse(
        Long id,
        Status status,
        String code,
        String name,
        CountryResponse country,
        Translation nameTranslations
) {
    public static AdminRegionResponse from(Region region) {
        if (region == null) return null;
        return new AdminRegionResponse(
                region.getId(),
                region.getStatus(),
                region.getCode(),
                region.getName() != null ? region.getName().get(Locale.ENGLISH) : null,
                CountryResponse.from(region.getCountry(), Locale.ENGLISH),
                region.getName()
        );
    }
}
