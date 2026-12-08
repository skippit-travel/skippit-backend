package com.skippit.transform.location;

import com.skippit.dto.location.*;
import com.skippit.model.location.Country;
import com.skippit.model.location.Location;
import com.skippit.model.location.LocationMapping;
import com.skippit.model.location.Region;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.transform.TransformOptions;

import java.util.Locale;

public class TransformLocation {
    private TransformLocation() {}

    public static final TransformOptions ADMIN_COUNTRY_OPTIONS = TransformOptions.of("id", "status", "code", "name", "iso");
    public static final TransformOptions PUBLIC_COUNTRY_OPTIONS = TransformOptions.of("id", "code", "name", "iso");
    public static final TransformOptions ADMIN_REGION_OPTIONS = TransformOptions.of("id", "status", "code", "name", "country");
    public static final TransformOptions PUBLIC_REGION_OPTIONS = TransformOptions.of("id", "code", "name", "country");
    public static final TransformOptions ADMIN_LOCATION_OPTIONS = TransformOptions.of("id", "status", "code", "name", "latitude", "longitude", "region");
    public static final TransformOptions PUBLIC_LOCATION_OPTIONS = TransformOptions.of("id", "code", "name", "latitude", "longitude", "region");

    public static Country getCountry(Long id) {
        if (id == null) return null;
        return Country.builder().id(id).build();
    }

    public static Country fromDto(AdminCountryDto dto) {
        return Country.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .name(dto.getNameTranslations())
                .iso(dto.getIso())
                .build();
    }

    public static CountryDto toDto(Country country, Locale locale, TransformOptions options) {
        if (country == null) return null;
        return populateCountryFields((CountryDto.CountryDtoBuilder) CountryDto.builder(), country, locale, options)
                .build();
    }

    public static AdminCountryDto toAdminDto(Country country) {
        if (country == null) return null;
        return populateCountryFields(
                (AdminCountryDto.AdminCountryDtoBuilder) AdminCountryDto.builder(),
                country,
                Locale.ENGLISH,
                TransformLocation.ADMIN_COUNTRY_OPTIONS
        )
                .nameTranslations(country.getName())
                .build();
    }

    private static <D extends CountryDto, B extends CountryDto.CountryDtoBuilder<D, B>> B populateCountryFields(
            B builder, Country country, Locale locale, TransformOptions options)
    {
        return builder
                .id(options.get("id", country.getId()))
                .status(options.get("status", country.getStatus()))
                .code(options.get("code", country.getCode()))
                .name(options.get("name", country.getName().get(locale)))
                .iso(options.get("iso", country.getIso()));
    }

    public static Region getRegion(Long id) {
        if (id == null) return null;
        return Region.builder().id(id).build();
    }

    public static Region fromDto(AdminRegionDto dto) {
        return Region.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .name(dto.getNameTranslations())
                .country(dto.getCountry() != null ? TransformLocation.getCountry(dto.getCountry().getId()) : null)
                .build();
    }

    public static Region fromDto(RegionDto dto) {
        return Region.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .build();
    }

    public static RegionDto toDto(Region region, Locale locale, TransformOptions options) {
        if (region == null) return null;
        return populateRegionFields((RegionDto.RegionDtoBuilder) RegionDto.builder(), region, locale, options)
                .build();
    }

    public static AdminRegionDto toAdminDto(Region region) {
        if (region == null) return null;
        return populateRegionFields(
                (AdminRegionDto.AdminRegionDtoBuilder) AdminRegionDto.builder(),
                region,
                Locale.ENGLISH,
                TransformLocation.ADMIN_REGION_OPTIONS
        )
                .nameTranslations(region.getName())
                .build();
    }

    private static <D extends RegionDto, B extends RegionDto.RegionDtoBuilder<D, B>> B populateRegionFields(
            B builder, Region region, Locale locale, TransformOptions options)
    {
        return builder
                .id(options.get("id", region.getId()))
                .status(options.get("status", region.getStatus()))
                .code(options.get("code", region.getCode()))
                .name(options.get("name", region.getName() != null ? region.getName().get(locale) : null))
                .country(options.get("country", TransformLocation.toDto(region.getCountry(), locale, TransformLocation.PUBLIC_COUNTRY_OPTIONS)));
    }

    public static Location getLocation(Long id) {
        return Location.builder()
                .id(id)
                .build();
    }

    public static LocationMapping newLocationMapping(Location location, Long externalLocationId, BookingManagerSource source) {
        var mappingId = LocationMapping.ID.builder()
                .locationFk(location.getId())
                .externalLocationId(externalLocationId)
                .source(source)
                .build();

        return LocationMapping.builder()
                .id(mappingId)
                .location(location)
                .source(source)
                .externalLocationId(externalLocationId)
                .build();
    }

    public static Location fromDto(AdminLocationDto dto) {
        return Location.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .name(dto.getNameTranslations())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .region(dto.getRegion() != null ? TransformLocation.getRegion(dto.getRegion().getId()) : null)
                .build();
    }

    public static LocationDto toDto(Location location) {
        return TransformLocation.toDto(location, Locale.ENGLISH, TransformLocation.PUBLIC_LOCATION_OPTIONS);
    }

    public static LocationDto toDto(Location location, Locale locale, TransformOptions options) {
        if (location == null) return null;
        return populateLocationFields((LocationDto.LocationDtoBuilder) LocationDto.builder(), location, locale, options)
                .build();
    }

    public static AdminLocationDto toAdminDto(Location location) {
        return populateLocationFields(
                (AdminLocationDto.AdminLocationDtoBuilder) AdminLocationDto.builder(),
                location,
                Locale.ENGLISH,
                TransformLocation.ADMIN_LOCATION_OPTIONS
        )
                .nameTranslations(location.getName())
                .nausysLocationMapping(location.getNausysMapping() != null
                        ? new LocationMappingDto(location.getNausysMapping().getExternalLocationId(), location.getNausysMapping().getSource())
                        : null
                )
                .build();
    }

    private static <D extends LocationDto, B extends LocationDto.LocationDtoBuilder<D, B>> B populateLocationFields(
            B builder, Location location, Locale locale, TransformOptions options)
    {
        return builder
                .id(options.get("id", location.getId()))
                .status(options.get("status", location.getStatus()))
                .code(options.get("code", location.getCode()))
                .name(options.get("name", location.getName() != null ? location.getName().get(locale) : null))
                .latitude(options.get("latitude", location.getLatitude()))
                .longitude(options.get("longitude", location.getLongitude()))
                .region(options.get("region", TransformLocation.toDto(location.getRegion(), locale, TransformLocation.PUBLIC_REGION_OPTIONS)));
    }
}
