package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.PlaceResponse;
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
public record ConversationBookingResponse(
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
        CancellationResponse cancellation,
        CompanionBookingResponse companion,
        @NotNull @JsonInclude List<BookingAction> actions
) {
    public static ConversationBookingResponse from(Booking booking, PlaceResponse departure, List<BookingAction> actions, MediaUrls mediaUrls) {
        return new ConversationBookingResponse(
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
                CancellationResponse.from(booking.getCancellation()),
                CompanionBookingResponse.from(booking.getCompanion(), mediaUrls),
                actions
        );
    }
}
