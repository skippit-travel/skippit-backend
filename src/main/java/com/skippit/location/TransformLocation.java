package com.skippit.location;

import com.skippit.product.BookingManagerSource;

public class TransformLocation {
    private TransformLocation() {}

    public static Country getCountry(Long id) {
        if (id == null) return null;
        return Country.builder().id(id).build();
    }

    public static Country fromDto(Long id, AdminCountryDto dto) {
        return Country.builder()
                .id(id)
                .status(dto.status())
                .code(dto.code())
                .name(dto.nameTranslations())
                .iso(dto.iso())
                .build();
    }

    public static Region getRegion(Long id) {
        if (id == null) return null;
        return Region.builder().id(id).build();
    }

    public static Region fromDto(Long id, AdminRegionDto dto) {
        return Region.builder()
                .id(id)
                .status(dto.status())
                .code(dto.code())
                .name(dto.nameTranslations())
                .country(dto.country() != null ? TransformLocation.getCountry(dto.country().id()) : null)
                .build();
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

    public static Location fromDto(Long id, AdminLocationDto dto) {
        return Location.builder()
                .id(id)
                .status(dto.status())
                .code(dto.code())
                .name(dto.nameTranslations())
                .latitude(dto.latitude())
                .longitude(dto.longitude())
                .region(dto.region() != null ? TransformLocation.getRegion(dto.region().id()) : null)
                .build();
    }
}
