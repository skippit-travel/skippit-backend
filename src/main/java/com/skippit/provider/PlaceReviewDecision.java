package com.skippit.provider;

import com.skippit.location.GeoRef;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PlaceReviewDecision(
        @NotNull(message = "review.action.null") Action action,
        @Pattern(regexp = GeoRef.PATTERN, message = "review.place.invalid") String place,
        @Pattern(regexp = GeoRef.PATTERN, message = "review.parent.invalid") String parent,
        String name
) {
    public enum Action { LINK, CREATE, EXCLUDE }
}
