package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.messaging.ConversationResponse;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserNameResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record BookingResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull UserNameResponse user,
        @NotNull ProductType productType,
        @NotNull BookStatus bookStatus,
        @NotNull PaymentStatus paymentStatus,
        Boolean requireApproval,
        Boolean isHighSeason,
        @NotNull ProductTeaserResponse product,
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @NotNull Integer guests,
        @NotNull OfferResponse offer,
        ConversationResponse conversation,
        CancellationResponse cancellation,
        BookingConfirmation confirmation
) {
    public static BookingResponse from(Booking booking, MediaUrls mediaUrls) {
        if (booking == null) return null;
        return new BookingResponse(
                booking.getId(),
                booking.getInsertedAt(),
                UserNameResponse.from(booking.getUser()),
                booking.getProductType(),
                booking.getBookStatus(),
                booking.getPaymentStatus(),
                booking.getRequireApproval(),
                booking.getIsHighSeason(),
                ProductTeaserResponse.from(booking.getProduct(), mediaUrls),
                booking.getFrom(),
                booking.getTo(),
                booking.getGuests(),
                OfferResponse.from(booking.getOffer()),
                ConversationResponse.from(booking.getConversation(), mediaUrls),
                CancellationResponse.from(booking.getCancellation()),
                booking.confirmation()
        );
    }
}
