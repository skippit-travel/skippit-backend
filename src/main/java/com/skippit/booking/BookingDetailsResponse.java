package com.skippit.booking;

import com.skippit.provider.PriceBreakdown;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.location.PlaceResponse;
import com.skippit.messaging.ConversationRefResponse;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.review.Review;
import com.skippit.review.ReviewResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.user.UserTeaserResponse;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record BookingDetailsResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull UserTeaserResponse user,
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
        @NotNull OfferResponse offer,
        ConversationRefResponse conversation,
        CancellationResponse cancellation,
        @NotNull Boolean customerCanCancel,
        @NotNull Boolean customerCanReview,
        ReviewResponse review,
        Integer cancellationRefund,
        Integer refundAmount,
        LocalDateTime refundedAt,
        CompanionBookingResponse companion,
        BookingConfirmation confirmation,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        PriceBreakdown breakdown
) {
    public static BookingDetailsResponse from(Booking booking, @Nullable PlaceResponse departure, @Nullable Review review, MediaUrls mediaUrls) {
        if (booking == null) return null;
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        boolean customerCanCancel = booking.isCancelableByCustomer(today);
        return new BookingDetailsResponse(
                booking.getId(),
                booking.getInsertedAt(),
                UserTeaserResponse.from(booking.getUser(), mediaUrls),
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
                OfferResponse.from(booking.getOffer()),
                ConversationRefResponse.from(booking.getConversation()),
                CancellationResponse.from(booking.getCancellation()),
                customerCanCancel,
                review == null && booking.isCompletedSkipperTrip(today),
                review == null ? null : ReviewResponse.from(review),
                customerCanCancel && booking.isPaid() ? booking.customerRefund(today) : null,
                booking.getRefundAmount(),
                booking.getRefundedAt(),
                CompanionBookingResponse.from(booking.getCompanion(), mediaUrls),
                booking.confirmation(),
                booking.getCheckInTime(),
                booking.getCheckOutTime(),
                booking.getBreakdown()
        );
    }
}
