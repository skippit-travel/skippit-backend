package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.Location;
import com.skippit.nausys.CharterCompanyResponse;
import com.skippit.nausys.NausysReservation;
import com.skippit.nausys.NausysReservationResponse;
import com.skippit.nausys.NssCharterCompany;
import com.skippit.product.BookingManagerSource;
import com.skippit.product.ExternalSource;
import com.skippit.product.Product;
import com.skippit.skipper.Skipper;
import com.skippit.user.User;
import com.skippit.yacht.Yacht;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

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
        LocalDateTime refundedAt,
        String message,
        String marina,
        CharterCompanyResponse charterCompany,
        boolean booksAtNausys,
        NausysReservationResponse nausysReservation,
        Long companionId,
        BookStatus companionStatus
) {
    public static AdminBookingResponse from(Booking booking, Map<String, NssCharterCompany> charterCompanies, boolean booksAtNausys, NausysReservation nausysReservation) {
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
                booking.getRefundAmount(),
                booking.getRefundedAt(),
                booking.getMessage(),
                yacht != null ? marina(yacht) : null,
                yacht != null ? charterCompany(yacht, charterCompanies) : null,
                booksAtNausys,
                NausysReservationResponse.from(nausysReservation),
                companion != null ? companion.getId() : null,
                companion != null ? companion.getBookStatus() : null
        );
    }

    private static String marina(Yacht yacht) {
        Location location = yacht.getLocation();
        return location != null && location.getName() != null ? location.getName().getTextEN() : null;
    }

    private static CharterCompanyResponse charterCompany(Yacht yacht, Map<String, NssCharterCompany> charterCompanies) {
        ExternalSource source = yacht.getExternalSource();
        if (source == null || source.getSource() != BookingManagerSource.NAUSYS) return null;
        return CharterCompanyResponse.from(charterCompanies.get(source.getCompanyId()));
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
