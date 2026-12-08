package com.skippit.dto.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.base.Translation;
import com.skippit.model.location.Location;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminLocationResponse(
        Long id,
        Status status,
        String code,
        String name,
        Float latitude,
        Float longitude,
        RegionResponse region,
        Translation nameTranslations,
        LocationMappingDto nausysLocationMapping
) {
    public static AdminLocationResponse from(Location location) {
        return new AdminLocationResponse(
                location.getId(),
                location.getStatus(),
                location.getCode(),
                location.getName() != null ? location.getName().get(Locale.ENGLISH) : null,
                location.getLatitude(),
                location.getLongitude(),
                RegionResponse.from(location.getRegion(), Locale.ENGLISH),
                location.getName(),
                location.getNausysMapping() != null
                        ? new LocationMappingDto(location.getNausysMapping().getExternalLocationId(), location.getNausysMapping().getSource())
                        : null
        );
    }
}
