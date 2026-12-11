package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.availability.Availability;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.common.ListUtils;
import com.skippit.product.ProductType;
import com.skippit.settings.SkippitSettings;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserPhotoResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperSearchResultResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull UserPhotoResponse user,
        @NotNull String name,
        List<CrewType> types,
        @NotNull Integer completedTrips,
        OfferResponse offer
) {
    public static SkipperSearchResultResponse from(
            Skipper skipper,
            List<LocalDate> days,
            SkippitSettings settings,
            Integer completedTrips,
            MediaUrls mediaUrls
    ) {
        Offer offer = null;
        if (!ListUtils.isEmpty(days)) {
            var dates = Optional.ofNullable(skipper.getAvailability())
                    .map(Availability::getDates)
                    .orElse(null);
            offer = Offer.forDates(days, dates, settings);
        }

        return new SkipperSearchResultResponse(
                skipper.getId(),
                skipper.getInsertedAt(),
                skipper.getDiscriminator(),
                UserPhotoResponse.from(skipper.getUser(), mediaUrls),
                skipper.getUser() != null ? skipper.getUser().getName() : null,
                List.copyOf(skipper.getTypes()),
                completedTrips,
                OfferResponse.from(offer)
        );
    }
}
