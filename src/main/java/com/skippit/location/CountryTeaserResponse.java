package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CountryTeaserResponse(@NotNull Long id, @NotNull String iso, @NotNull String name) {
    public static CountryTeaserResponse from(Country country) {
        if (country == null) return null;
        return new CountryTeaserResponse(
                country.getId(),
                country.getIso(),
                country.getName() != null ? country.getName().get(Locale.ENGLISH) : null
        );
    }
}
