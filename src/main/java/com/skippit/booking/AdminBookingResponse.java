package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.Product;
import com.skippit.skipper.Skipper;
import com.skippit.yacht.Yacht;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminBookingResponse(
        Long id,
        String customerName,
        String customerEmail,
        String productName,
        LocalDate from,
        LocalDate to,
        Integer guests,
        Integer total,
        BookStatus bookStatus,
        PaymentStatus paymentStatus,
        Boolean requireApproval,
        boolean cardAuthorized,
        Integer refundAmount,
        LocalDateTime refundedAt
) {
    public static AdminBookingResponse from(Booking booking) {
        return new AdminBookingResponse(
                booking.getId(),
                booking.getUser().getName(true),
                booking.getUser().getCredentials().getUsername(),
                productName(booking.getProduct()),
                booking.getFrom(),
                booking.getTo(),
                booking.getGuests(),
                booking.getOffer() != null ? booking.getOffer().getTotal() : null,
                booking.getBookStatus(),
                booking.getPaymentStatus(),
                booking.getRequireApproval(),
                booking.getBookStatus() == BookStatus.APPROVAL_PENDING && booking.holdsAuthorizedPayment(),
                booking.getRefundAmount(),
                booking.getRefundedAt()
        );
    }

    private static String productName(Product product) {
        if (product instanceof Yacht yacht) return yacht.getName();
        if (product instanceof Skipper skipper) return skipper.getName(true);
        return null;
    }
}
