package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.booking.OfferResponse;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.availability.Availability;
import com.skippit.model.book.Offer;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.utils.ListUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtSearchResultResponse(
        Long id,
        LocalDateTime insertedAt,
        String name,
        ImageResponse image,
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
