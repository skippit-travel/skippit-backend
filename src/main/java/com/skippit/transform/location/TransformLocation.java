package com.skippit.transform.location;

import com.skippit.dto.location.*;
import com.skippit.model.location.Country;
import com.skippit.model.location.Location;
import com.skippit.model.location.Region;
import com.skippit.transform.TransformOptions;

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
        // TODO: Receive locale in params and choose the correct text
        return TransformLocation.toDto(location, Locale.ENGLISH, TransformOptions.of());
    }

    public static LocationDto toDto(Location location, Locale locale, TransformOptions options) {
        return populateProductFields((LocationDto.LocationDtoBuilder) LocationDto.builder(), location, locale, options)
                .build();
//        return LocationDto.builder()
//                .id(location.getId())
//                .name(location.getName().get(locale))
//                .latitude(location.getLatitude())
//                .longitude(location.getLongitude())
//                .region(TransformLocation.toDto(location.getRegion()))
//                .build();
    }

    public static AdminLocationDto toAdminDto(Location location, Locale locale) {
        return populateProductFields((AdminLocationDto.AdminLocationDtoBuilder) AdminLocationDto.builder(), location, locale, TransformOptions.of())
                .nausysLocationMapping(location.getNausysMapping() != null
                        ? new LocationMappingDto(location.getNausysMapping().getExternalLocationId(), location.getNausysMapping().getSource())
                        : null
                )
                .build();
    }

    private static <D extends LocationDto, B extends LocationDto.LocationDtoBuilder<D, B>> B populateProductFields(
            B builder, Location location, Locale locale, TransformOptions options)
    {
        return builder
                .id(location.getId())
                .name(location.getName().get(locale))
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .region(TransformLocation.toDto(location.getRegion()));
    }
}
