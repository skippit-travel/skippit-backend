package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CrewListingTeaserResponse(Long id, Status status, String name, ImageResponse userPhoto) {
    public static CrewListingTeaserResponse from(Crew crew, MediaUrls mediaUrls) {
        return new CrewListingTeaserResponse(
                crew.getId(),
                crew.getStatus(),
                crew.getName(true),
                crew.getUser()
                        .getUserDetails()
                        .getPhotos()
                        .stream()
                        .findFirst()
                        .map(photo -> ImageResponse.from(photo, mediaUrls))
                        .orElse(null)
        );
    }
}
