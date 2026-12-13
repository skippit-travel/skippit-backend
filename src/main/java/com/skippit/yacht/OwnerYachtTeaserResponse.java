package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.storage.ImageResponse;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OwnerYachtTeaserResponse(
        @NotNull Long id,
        String name,
        @NotNull Status status,
        ImageResponse photo,
        ListingPause paused,
        @NotNull Boolean sellable,
        ReviewState review
) {
}
