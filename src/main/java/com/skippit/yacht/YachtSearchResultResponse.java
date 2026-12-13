package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.location.PlaceResponse;
import com.skippit.search.PriceBasis;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtSearchResultResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull String name,
        ImageResponse image,
        YachtCategoryResponse category,
        Integer maxPersons,
        Integer cabins,
        @NotNull CharterType charterType,
        @NotNull @JsonInclude List<PlaceResponse> departures,
        @NotNull OfferResponse offer,
        @NotNull PriceBasis priceBasis,
        IndicativeStayResponse stay
) {
    public record IndicativeStayResponse(@NotNull Long nights, @NotNull OfferResponse offer) {}

    public static YachtSearchResultResponse from(Yacht yacht, List<PlaceResponse> departures, Offer offer, PriceBasis priceBasis, Long stayNights, Offer stay,
                                                 MediaUrls mediaUrls, Locale locale) {
        Vessel vessel = yacht.getVessel();
        return new YachtSearchResultResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getName(),
                YachtPhotos.main(yacht, mediaUrls),
                vessel.getModel() == null ? null : YachtCategoryResponse.from(vessel.getModel().getCategory(), locale),
                yacht.getMaxPersons(),
                vessel.getCabins(),
                yacht.getCharterType(),
                departures,
                OfferResponse.from(offer),
                priceBasis,
                stay == null ? null : new IndicativeStayResponse(stayNights, OfferResponse.from(stay))
        );
    }
}
