package com.skippit.transform.location;

import com.skippit.dto.location.*;
import com.skippit.model.location.Country;
import com.skippit.model.location.Location;
import com.skippit.model.location.LocationMapping;
import com.skippit.model.location.Region;
import com.skippit.model.product.BookingManagerSource;

public class TransformLocation {
    private TransformLocation() {}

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
}
