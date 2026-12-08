package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.location.Country;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CountryResponse(Long id, String iso, String code, String name) {
    public static CountryResponse from(Country country, Locale locale) {
        if (country == null) return null;
        return new CountryResponse(country.getId(), country.getIso(), country.getCode(), country.getName().get(locale));
    }
}
