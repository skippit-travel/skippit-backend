package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.messaging.ConversationRefResponse;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserTeaserResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record BookingDetailsResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull UserTeaserResponse user,
        @NotNull ProductType productType,
        @NotNull BookStatus bookStatus,
        @NotNull PaymentStatus paymentStatus,
        Boolean isHighSeason,
        @NotNull ProductTeaserResponse product,
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @NotNull Integer guests,
        @NotNull OfferResponse offer,
        ConversationRefResponse conversation,
        CancellationResponse cancellation,
        @NotNull Boolean customerCanCancel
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
                CancellationResponse.from(booking.getCancellation()),
                booking.isCancelableByCustomer(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS))
        );
    }
}
