package com.skippit.transform.area;

import com.skippit.dto.location.CountryDto;
import com.skippit.model.location.Country;

import java.util.Locale;

/**
 * @author TnT
 */
public class TransformCountry {

	/**
	 * Private constructor to hide the public implicit one
	 */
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
                // TODO: Receive locale in params and choose the correct text
                .name(country.getName() != null ? country.getName().get(Locale.ENGLISH) : null)
                .build();
    }
}
