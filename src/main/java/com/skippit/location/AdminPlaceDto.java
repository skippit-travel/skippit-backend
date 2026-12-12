package com.skippit.location;

import com.skippit.common.HasEnglishText;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record AdminPlaceDto(
        @NotNull(message = "place.status.null") Status status,
        @NotNull(message = "place.kind.null") PlaceKind kind,
        @NotNull(message = "place.parent.null") @Pattern(regexp = GeoRef.PATTERN, message = "place.parent.invalid") String parent,
        @HasEnglishText(message = "place.nameTranslations.textEN.null") Translation nameTranslations,
        List<@NotBlank(message = "place.aliases.blank") String> aliases,
        @DecimalMin(value = "-90", message = "place.latitude.invalid") @DecimalMax(value = "90", message = "place.latitude.invalid") Double latitude,
        @DecimalMin(value = "-180", message = "place.longitude.invalid") @DecimalMax(value = "180", message = "place.longitude.invalid") Double longitude,
        Long nausysLocationId
) {
}
