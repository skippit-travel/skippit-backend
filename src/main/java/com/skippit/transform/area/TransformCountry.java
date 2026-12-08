package com.skippit.transform.area;

import com.skippit.dto.location.CountryDto;
import com.skippit.model.location.Country;

import java.util.Locale;

public class TransformCountry {
    private TransformCountry() {}

    public static Country getCountry(Long id) {
        return Country.builder()
                .id(id)
                .build();
    }

    public static CountryDto toDto(Country country) {
        return CountryDto
                .builder()
                .id(country.getId())
                .iso(country.getIso())
                .name(country.getName() != null ? country.getName().get(Locale.ENGLISH) : null)
                .build();
    }
}
