package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.base.Translation;
import com.skippit.model.location.Country;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminCountryResponse(
        Long id,
        Status status,
        String iso,
        String code,
        String name,
        Translation nameTranslations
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
