package com.skippit.transform.location;

import com.skippit.dto.location.CountryDto;
import com.skippit.dto.location.LocationDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.model.location.Country;
import com.skippit.model.location.Location;
import com.skippit.model.location.Region;

import java.util.Locale;

public class TransformLocation {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformLocation() {}

    public static CountryDto toDto(Country country) {
        return CountryDto.builder()
                .id(country.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(country.getName().get(Locale.ENGLISH))
                .iso(country.getIso())
                .build();
    }

    public static RegionDto toDto(Region region) {
        return RegionDto.builder()
                .id(region.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(region.getName().get(Locale.ENGLISH))
                .country(TransformLocation.toDto(region.getCountry()))
                .build();
    }

    public static LocationDto toDto(Location location) {
        return LocationDto.builder()
                .id(location.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(location.getName().get(Locale.ENGLISH))
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .region(TransformLocation.toDto(location.getRegion()))
                .build();
    }
}
