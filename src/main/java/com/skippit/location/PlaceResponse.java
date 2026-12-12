package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PlaceResponse(
        @NotNull @Pattern(regexp = GeoRef.PATTERN) String ref,
        @NotNull Long id,
        @NotNull PlaceKind kind,
        @NotNull String name,
        @NotNull @JsonInclude List<String> ancestors,
        Double latitude,
        Double longitude
) {
    public static PlaceResponse from(Country country, Locale locale) {
        if (country == null) return null;
        return new PlaceResponse(GeoRef.of(country).toString(), country.getId(), PlaceKind.COUNTRY, country.getName().get(locale), List.of(), null, null);
    }

    public static PlaceResponse from(Place place, List<String> ancestors, Locale locale) {
        return new PlaceResponse(
                GeoRef.of(place).toString(),
                place.getId(),
                place.getKind(),
                place.getName().get(locale),
                ancestors,
                place.getLatitude(),
                place.getLongitude()
        );
    }
}
