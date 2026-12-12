package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminPlaceResponse(
        @NotNull Long id,
        @NotNull String ref,
        @NotNull Status status,
        @NotNull PlaceKind kind,
        @NotNull Long countryId,
        @NotNull String parent,
        @NotNull String name,
        @NotNull @JsonInclude List<String> ancestors,
        @NotNull Translation nameTranslations,
        @NotNull @JsonInclude List<String> aliases,
        Double latitude,
        Double longitude,
        Long nausysLocationId,
        @NotNull @JsonInclude Boolean open,
        @NotNull GeoImpact impact
) {
}
