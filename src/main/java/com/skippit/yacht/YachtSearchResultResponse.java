package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtSearchResultResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull String name,
        @NotNull ImageResponse image,
        OfferResponse offer
) {
    public static YachtSearchResultResponse from(Yacht yacht, Offer offer, MediaUrls mediaUrls) {
        return new YachtSearchResultResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getName(),
                YachtPhotos.main(yacht, mediaUrls),
                OfferResponse.from(offer)
        );
    }
}
