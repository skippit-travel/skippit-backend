package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CountryResponse(@NotNull Long id, @NotNull String iso, String code, @NotNull String name) {
    public static CountryResponse from(Country country, Locale locale) {
        if (country == null) return null;
        return new CountryResponse(country.getId(), country.getIso(), country.getCode(), country.getName().get(locale));
    }
}
