package com.tnt.skipper.transform.area;

import com.tnt.skipper.dto.area.CountryDto;
import com.tnt.skipper.model.area.Country;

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
                .name(country.getName())
                .build();
    }
}
