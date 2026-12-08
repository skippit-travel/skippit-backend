package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserNameResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ConversationBookingResponse(
        Long id,
        LocalDateTime insertedAt,
        UserNameResponse user,
        ProductType productType,
        BookStatus bookStatus,
        PaymentStatus paymentStatus,
        Boolean isHighSeason,
        ProductTeaserResponse product,
        LocalDate from,
        LocalDate to,
        Integer guests,
        OfferResponse offer,
        CancellationResponse cancellation
) {
    public static ConversationBookingResponse from(Booking booking, MediaUrls mediaUrls) {
        if (booking == null) return null;
        return new ConversationBookingResponse(
                booking.getId(),
                booking.getInsertedAt(),
                UserNameResponse.from(booking.getUser()),
                booking.getProductType(),
                booking.getBookStatus(),
                booking.getPaymentStatus(),
                booking.getIsHighSeason(),
                ProductTeaserResponse.from(booking.getProduct(), mediaUrls),
                booking.getFrom(),
                booking.getTo(),
                booking.getGuests(),
                OfferResponse.from(booking.getOffer()),
                CancellationResponse.from(booking.getCancellation())
        );
    }
}
