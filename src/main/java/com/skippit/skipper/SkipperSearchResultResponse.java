package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.product.ProductType;
import com.skippit.search.PriceBasis;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserPhotoResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperSearchResultResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull UserPhotoResponse user,
        @NotNull String name,
        List<CrewType> types,
        @NotNull Integer completedTrips,
        @NotNull OfferResponse offer,
        @NotNull PriceBasis priceBasis
) {
    public static SkipperSearchResultResponse from(Skipper skipper, Offer offer, PriceBasis priceBasis, Integer completedTrips, MediaUrls mediaUrls) {
        return new SkipperSearchResultResponse(
                skipper.getId(),
                skipper.getInsertedAt(),
                skipper.getDiscriminator(),
                UserPhotoResponse.from(skipper.getUser(), mediaUrls),
                skipper.getUser() != null ? skipper.getUser().getName() : null,
                List.copyOf(skipper.getTypes()),
                completedTrips == null ? 0 : completedTrips,
                OfferResponse.from(offer),
                priceBasis
        );
    }
}
