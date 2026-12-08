package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserPhotoResponse;
import com.skippit.dto.booking.OfferResponse;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.availability.Availability;
import com.skippit.model.book.Offer;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.SkipperType;
import com.skippit.service.file.storage.MediaUrls;
import com.skippit.utils.ListUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperSearchResultResponse(
        Long id,
        LocalDateTime insertedAt,
        ProductType type,
        UserPhotoResponse user,
        String name,
        List<SkipperType> types,
        Integer completedTrips,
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
