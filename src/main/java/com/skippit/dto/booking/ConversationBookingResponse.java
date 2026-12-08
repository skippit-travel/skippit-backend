package com.skippit.dto.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserNameResponse;
import com.skippit.dto.product.ProductTeaserResponse;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.book.PaymentStatus;
import com.skippit.model.product.ProductType;
import com.skippit.service.file.storage.MediaUrls;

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
