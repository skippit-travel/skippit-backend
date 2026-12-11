package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminRegionResponse(
        @NotNull Long id,
        @NotNull Status status,
        String code,
        @NotNull String name,
        CountryResponse country,
        @NotNull Translation nameTranslations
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
