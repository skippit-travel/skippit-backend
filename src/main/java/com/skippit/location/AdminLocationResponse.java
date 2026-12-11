package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminLocationResponse(
        @NotNull Long id,
        @NotNull Status status,
        String code,
        @NotNull String name,
        Float latitude,
        Float longitude,
        RegionResponse region,
        @NotNull Translation nameTranslations,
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
