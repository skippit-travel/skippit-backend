package com.skippit.listing;

import com.skippit.location.GeoRef;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record SkipperAreasEditDto(@NotNull(message = "null") List<@NotNull(message = "null") @Pattern(regexp = GeoRef.PATTERN) String> areas) {
}
