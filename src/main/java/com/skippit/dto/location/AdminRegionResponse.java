package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.base.Translation;
import com.skippit.model.location.Region;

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
