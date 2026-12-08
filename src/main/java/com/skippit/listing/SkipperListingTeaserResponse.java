package com.skippit.listing;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.skipper.Skipper;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperListingTeaserResponse(Long id, Status status, String name, ImageResponse userPhoto) {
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
