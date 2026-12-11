package com.skippit.listing;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.skipper.Skipper;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperListingTeaserResponse(@NotNull Long id, @NotNull Status status, @NotNull String name, ImageResponse userPhoto) {
    public static SkipperListingTeaserResponse from(Skipper skipper, MediaUrls mediaUrls) {
        return new SkipperListingTeaserResponse(
                skipper.getId(),
                skipper.getStatus(),
                skipper.getName(true),
                skipper.getUser()
                        .getUserDetails()
                        .getPhotos()
                        .stream()
                        .findFirst()
                        .map(photo -> ImageResponse.from(photo, mediaUrls))
                        .orElse(null)
        );
    }
}
