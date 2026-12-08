package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.base.Status;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.service.file.storage.MediaUrls;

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
