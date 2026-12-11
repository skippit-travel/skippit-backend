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
        String iso,
        String code,
        @NotNull String name,
        @NotNull Translation nameTranslations
) {
    public static AdminCountryResponse from(Country country) {
        if (country == null) return null;
        return new AdminCountryResponse(
                country.getId(),
                country.getStatus(),
                country.getIso(),
                country.getCode(),
                country.getName().get(Locale.ENGLISH),
                country.getName()
        );
    }
}
