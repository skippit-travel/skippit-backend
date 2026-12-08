package com.skippit.dto.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserTeaserResponse;
import com.skippit.dto.product.ProductTeaserResponse;
import com.skippit.feature.messaging.ConversationRefResponse;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.book.PaymentStatus;
import com.skippit.model.product.ProductType;
import com.skippit.service.file.storage.MediaUrls;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record BookingDetailsResponse(
        Long id,
        LocalDateTime insertedAt,
        UserTeaserResponse user,
        ProductType productType,
        BookStatus bookStatus,
        PaymentStatus paymentStatus,
        Boolean isHighSeason,
        ProductTeaserResponse product,
        LocalDate from,
        LocalDate to,
        Integer guests,
        OfferResponse offer,
        ConversationRefResponse conversation,
        CancellationResponse cancellation
) {
    public static BookingDetailsResponse from(Booking booking, MediaUrls mediaUrls) {
        if (booking == null) return null;
        return new BookingDetailsResponse(
                booking.getId(),
                booking.getInsertedAt(),
                UserTeaserResponse.from(booking.getUser(), mediaUrls),
                booking.getProductType(),
                booking.getBookStatus(),
                booking.getPaymentStatus(),
                booking.getIsHighSeason(),
                ProductTeaserResponse.from(booking.getProduct(), mediaUrls),
                booking.getFrom(),
                booking.getTo(),
                booking.getGuests(),
                OfferResponse.from(booking.getOffer()),
                ConversationRefResponse.from(booking.getConversation()),
                CancellationResponse.from(booking.getCancellation())
        );
    }
}
