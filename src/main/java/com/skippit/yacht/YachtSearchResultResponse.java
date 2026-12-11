package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.availability.Availability;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.common.ListUtils;
import com.skippit.settings.SkippitSettings;
import com.skippit.storage.ImageResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtSearchResultResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull String name,
        @NotNull ImageResponse image,
        OfferResponse offer
) {
    public static YachtSearchResultResponse from(Yacht yacht, List<LocalDate> days, SkippitSettings settings) {
        Offer offer = null;
        if (!ListUtils.isEmpty(days)) {
            var dates = Optional.ofNullable(yacht.getAvailability())
                    .map(Availability::getDates)
                    .orElse(null);
            offer = Offer.forDates(days, dates, settings);
        }

        return new YachtSearchResultResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getName(),
                ImageResponse.fromNausys(yacht.getMainImage()),
                OfferResponse.from(offer)
        );
    }
}
