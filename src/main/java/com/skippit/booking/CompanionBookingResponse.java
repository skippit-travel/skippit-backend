package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CompanionBookingResponse(
        @NotNull Long id,
        @NotNull ProductTeaserResponse product,
        @NotNull BookStatus bookStatus,
        @NotNull Boolean endsWithThisBooking
) {
    public static CompanionBookingResponse from(Booking booking, MediaUrls mediaUrls) {
        if (booking == null) return null;
        return new CompanionBookingResponse(
                booking.getId(),
                ProductTeaserResponse.from(booking.getProduct(), mediaUrls),
                booking.getBookStatus(),
                booking.endsWithCompanion()
        );
    }
}
