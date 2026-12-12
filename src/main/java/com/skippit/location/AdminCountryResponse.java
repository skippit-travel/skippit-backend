package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminCountryResponse(
        @NotNull Long id,
        @NotNull Status status,
        @NotNull String iso,
        String code,
        @NotNull String name,
        @NotNull Translation nameTranslations,
        @NotNull @JsonInclude Boolean marketEnabled,
        @NotNull GeoImpact impact,
        @NotNull @JsonInclude Long companies
) {
    public static AdminCountryResponse from(Country country, GeoImpact impact, long companies) {
        return new AdminCountryResponse(
                country.getId(),
                country.getStatus(),
                country.getIso(),
                country.getCode(),
                country.getName().get(Locale.ENGLISH),
                country.getName(),
                country.isMarketEnabled(),
                impact,
                companies
        );
    }
}
