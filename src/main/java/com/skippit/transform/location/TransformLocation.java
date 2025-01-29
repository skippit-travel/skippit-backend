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

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformLocation() {}

    public static final TransformOptions ADMIN_COUNTRY_OPTIONS = TransformOptions.of("id", "status", "code", "name", "iso");
    public static final TransformOptions PUBLIC_COUNTRY_OPTIONS = TransformOptions.of("id", "code", "name", "iso");
    public static final TransformOptions ADMIN_REGION_OPTIONS = TransformOptions.of("id", "status", "code", "name", "country");
    public static final TransformOptions PUBLIC_REGION_OPTIONS = TransformOptions.of("id", "code", "name", "country");
    public static final TransformOptions ADMIN_LOCATION_OPTIONS = TransformOptions.of("id", "status", "code", "name", "latitude", "longitude", "region");
    public static final TransformOptions PUBLIC_LOCATION_OPTIONS = TransformOptions.of("id", "code", "name", "latitude", "longitude", "region");

    // ==========================================================
    //                      START COUNTRY
    // ----------------------------------------------------------

    /**
     * Constructs and returns a {@code Country} instance based on the provided identifier.
     * If the identifier is {@code null}, the method returns {@code null}.
     *
     * @param id The unique identifier of the {@code Country} to be retrieved. May be {@code null}.
     * @return Country
     */
    public static Country getCountry(Long id) {
        if (id == null) return null;
        return Country.builder().id(id).build();
    }

    /**
     * Converts an {@code AdminCountryDto} to a {@code Country} entity.
     *
     * @param dto AdminCountryDto - The {@code AdminCountryDto} containing the data to populate the {@code Country} entity.
     * @return Country
     */
    public static Country fromDto(AdminCountryDto dto) {
        return Country.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .name(dto.getNameTranslations())
                .iso(dto.getIso())
                .build();
    }

    /**
     * Converts a {@code Country} entity to its corresponding {@code CountryDto} using the specified locale
     * and transformation options.
     *
     * @param country The {@code Country} entity to be transformed. If null, the method returns null.
     * @param locale  The {@code Locale} to determine the language for localized fields.
     * @param options The {@code TransformOptions} for field selection and transformation configuration.
     * @return CountryDto
     */
    public static CountryDto toDto(Country country, Locale locale, TransformOptions options) {
        if (country == null) return null;
        return populateCountryFields((CountryDto.CountryDtoBuilder) CountryDto.builder(), country, locale, options)
                .build();
    }

    /**
     * Converts a {@code Country} entity into an {@code AdminCountryDto}.
     *
     * @param country the {@code Country} entity to be transformed. If {@code null}, the method returns {@code null}.
     * @return AdminCountryDto
     */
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

    /**
     * Populates the fields of a {@code CountryDtoBuilder} with data from a {@code Country} entity.
     *
     * @param <D>      The type of the {@code CountryDto} being built.
     * @param <B>      The type of the {@code CountryDtoBuilder} for the {@code CountryDto}.
     * @param builder  The {@code CountryDtoBuilder} instance to populate.
     * @param country  The {@code Country} entity containing the data to populate the builder.
     * @param locale   The {@code Locale} used to determine the language for localized fields.
     * @param options  The {@code TransformOptions} for configuring field selection and transformation rules.
     * @return The populated builder instance of type {@code B}.
     */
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

    // ----------------------------------------------------------
    //                      END COUNTRY
    // ==========================================================

    // ==========================================================
    //                      START REGION
    // ----------------------------------------------------------

    /**
     * Retrieves a Region instance based on the provided identifier. If the identifier is null, the method returns null.
     *
     * @param id The unique identifier of the Region to be retrieved. May be null.
     * @return The constructed Region instance with the specified identifier or null if the id is null.
     */
    public static Region getRegion(Long id) {
        if (id == null) return null;
        return Region.builder().id(id).build();
    }

    /**
     * Converts an instance of {@code AdminRegionDto} to a {@code Region} entity.
     *
     * @param dto The {@code AdminRegionDto} containing data to populate the {@code Region} entity.
     * @return Region
     */
    public static Region fromDto(AdminRegionDto dto) {
        return Region.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .name(dto.getNameTranslations())
                .country(dto.getCountry() != null ? TransformLocation.getCountry(dto.getCountry().getId()) : null)
                .build();
    }

    /**
     * Converts a {@code RegionDto} instance to a {@code Region} entity.
     *
     * @param dto The {@code RegionDto} containing the data to populate the {@code Region} entity. Must not be null.
     * @return Region
     */
    public static Region fromDto(RegionDto dto) {
        return Region.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .build();
    }

    /**
     * Converts a Region entity to its corresponding RegionDto using the specified locale and transformation options.
     *
     * @param region The Region entity to be transformed. If null, the method returns null.
     * @param locale The Locale to determine the language for localized fields.
     * @param options The TransformOptions for field selection and transformation configuration.
     * @return RegionDto
     */
    public static RegionDto toDto(Region region, Locale locale, TransformOptions options) {
        if (region == null) return null;
        return populateRegionFields((RegionDto.RegionDtoBuilder) RegionDto.builder(), region, locale, options)
                .build();
    }

    /**
     * Converts a {@code Region} entity into an {@code AdminRegionDto}.
     *
     * @param region the {@code Region} entity to be transformed. If {@code null}, the method returns {@code null}.
     * @return AdminRegionDto
     */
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

    /**
     * Populates the fields of a {@code RegionDto} builder with data from a {@code Region} entity.
     *
     * @param <D>      The type of the {@code RegionDto} being built.
     * @param <B>      The type of the {@code RegionDtoBuilder} for the {@code RegionDto}.
     * @param builder  The {@code RegionDtoBuilder} instance to populate.
     * @param region   The {@code Region} entity containing the data to populate the builder.
     * @param locale   The {@code Locale} to determine the language for localized fields.
     * @param options  The {@code TransformOptions} for field selection and transformation control.
     * @return The populated builder instance.
     */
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

    // ----------------------------------------------------------
    //                      END REGION
    // ==========================================================


    // ==========================================================
    //                      START LOCATION
    // ----------------------------------------------------------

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

    /**
     * Converts an instance of AdminLocationDto to a Location entity.
     *
     * @param dto AdminLocationDto - The data transfer object containing the information
     *            to populate a new Location entity.
     * @return Location - The resulting Location entity populated with data from the dto.
     */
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

    /**
     * Converts a Location entity to its corresponding LocationDto.
     *
     * @param location Location - The Location entity to be transformed.
     * @return LocationDto
     */
    public static LocationDto toDto(Location location) {
        // TODO: Receive locale in params and choose the correct text
        return TransformLocation.toDto(location, Locale.ENGLISH, TransformLocation.PUBLIC_LOCATION_OPTIONS);
    }

    /**
     * Converts a Location entity to its corresponding LocationDto using the specified locale and transformation options.
     *
     * @param location The Location entity to be transformed.
     * @param locale The Locale to determine the language for localized fields.
     * @param options The TransformOptions to configure field selection and transformation.
     * @return LocationDto
     */
    public static LocationDto toDto(Location location, Locale locale, TransformOptions options) {
        if (location == null) return null;
        return populateLocationFields((LocationDto.LocationDtoBuilder) LocationDto.builder(), location, locale, options)
                .build();
    }

    /**
     * Converts a Location entity to an AdminLocationDto using the specified transformation rules.
     *
     * @param location Location - The Location entity to be transformed.
     * @return AdminLocationDto
     */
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

    /**
     * Populates the fields of a LocationDto builder with data from a Location entity.
     *
     * @param <D>      The type of the LocationDto being built.
     * @param <B>      The type of the LocationDtoBuilder for the LocationDto.
     * @param builder  The LocationDtoBuilder instance to populate.
     * @param location The Location entity containing the data to populate the builder.
     * @param locale   The Locale to determine the language for localized fields.
     * @param options  The TransformOptions for field selection and transformation control.
     * @return The populated builder instance.
     */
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
    // ----------------------------------------------------------
    //                      END LOCATION
    // ==========================================================
}
