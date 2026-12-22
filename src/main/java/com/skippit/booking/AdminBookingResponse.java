package com.skippit.booking;

import com.skippit.provider.PriceBreakdown;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.Product;
import com.skippit.provider.SupplierState;
import com.skippit.skipper.Skipper;
import com.skippit.user.User;
import com.skippit.yacht.OperatorResponse;
import com.skippit.yacht.Yacht;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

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
        Instant paymentDueAt,
        Integer refundAmount,
        LocalDateTime refundedAt,
        String message,
        String marina,
        OperatorResponse operator,
        boolean booksWithSupplier,
        SupplierState supplier,
        Long companionId,
        BookStatus companionStatus,
        SupplierProgress supplierProgress,
        String supplierTask,
        LocalDateTime supplierDeadline,
        String supplierEvidence,
        LocalDateTime supplierCheckedAt,
        LocalDateTime supplierCancellationAcknowledgedAt,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        PriceBreakdown breakdown,
        @NotNull @JsonInclude List<BookingAction> actions
) {
    public static AdminBookingResponse from(Booking booking, boolean booksWithSupplier, boolean hasSupplierWork, SupplierState supplier) {
        Yacht yacht = booking.getProduct() instanceof Yacht bookedYacht ? bookedYacht : null;
        Booking companion = booking.getCompanion();
        User customer = booking.getUser();
        return new AdminBookingResponse(
                booking.getId(),
                name(customer),
                customer != null ? customer.getCredentials().getUsername() : null,
                productName(booking.getProduct()),
                booking.getFrom(),
                booking.getTo(),
                booking.getGuests(),
                booking.getOffer() != null ? booking.getOffer().getTotal() : null,
                booking.getBookStatus(),
                booking.getPaymentStatus(),
                booking.getRequireApproval(),
                booking.awaitsApproval() && booking.holdsAuthorizedPayment(),
                booking.paymentDueMoment(),
                booking.getRefundAmount(),
                booking.getRefundedAt(),
                booking.getMessage(),
                booking.getDeparture() != null ? booking.getDeparture().getName().getTextEN() : null,
                yacht != null ? OperatorResponse.from(yacht.getOperator()) : null,
                booksWithSupplier,
                supplier,
                companion != null ? companion.getId() : null,
                companion != null ? companion.getBookStatus() : null,
                booking.getSupplierStatus(),
                booking.getSupplierTask(),
                booking.getSupplierDeadline(),
                booking.getSupplierEvidence(),
                booking.getSupplierCheckedAt(),
                booking.getSupplierCancellationAcknowledgedAt(),
                booking.getCheckInTime(),
                booking.getCheckOutTime(),
                booking.getBreakdown(),
                booking.adminActions(hasSupplierWork)
        );
    }

    public static String productName(Product product) {
        if (product instanceof Yacht yacht) return yacht.getName();
        if (product instanceof Skipper skipper) return name(skipper.getUser());
        return null;
    }

    private static String name(User user) {
        return user != null ? user.getName(true) : null;
    }
}
