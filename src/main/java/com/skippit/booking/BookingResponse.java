package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.PlaceResponse;
import com.skippit.messaging.ConversationRefResponse;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserNameResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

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
        PlaceResponse departure,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        @NotNull OfferResponse offer,
        ConversationRefResponse conversation,
        CancellationResponse cancellation,
        BookingConfirmation confirmation,
        CompanionBookingResponse companion,
        @NotNull @JsonInclude List<BookingAction> actions
) {
    public static BookingResponse from(Booking booking, PlaceResponse departure, List<BookingAction> actions, MediaUrls mediaUrls) {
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
                departure,
                booking.getCheckInTime(),
                booking.getCheckOutTime(),
                OfferResponse.from(booking.getOffer()),
                ConversationRefResponse.from(booking.getConversation()),
                CancellationResponse.from(booking.getCancellation()),
                booking.confirmation(),
                CompanionBookingResponse.from(booking.getCompanion(), mediaUrls),
                actions
        );
    }
}
