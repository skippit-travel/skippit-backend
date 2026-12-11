package com.skippit.payment;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.AdminBookingResponse;
import com.skippit.booking.BookStatus;
import com.skippit.booking.Booking;
import com.skippit.user.User;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminPayoutResponse(
        @NotNull Long bookingId,
        @NotNull BookStatus bookStatus,
        String ownerName,
        String ownerEmail,
        String productName,
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @NotNull Integer amount,
        @NotNull LocalDate dueDate,
        @NotNull Boolean due,
        LocalDateTime paidAt,
        String holderName,
        String iban,
        String bankName,
        String swift
) {
    public static AdminPayoutResponse of(Booking booking, LocalDate dueDate, boolean due, @Nullable PayoutOption account) {
        User owner = booking.getProduct().getUser();
        Payout payout = booking.getPayout();
        return new AdminPayoutResponse(
                booking.getId(),
                booking.getBookStatus(),
                owner != null ? owner.getName(true) : null,
                owner != null ? owner.getCredentials().findContactEmail().orElse(null) : null,
                AdminBookingResponse.productName(booking.getProduct()),
                booking.getFrom(),
                booking.getTo(),
                payout != null ? payout.getAmount() : booking.ownerShare(),
                dueDate,
                due,
                payout != null ? payout.getPaidAt() : null,
                payout != null ? payout.getHolderName() : account != null ? account.getHolderName() : null,
                payout != null ? payout.getIban() : account != null ? account.getIban() : null,
                payout == null && account != null ? account.getBankName() : null,
                payout == null && account != null ? account.getSwift() : null
        );
    }
}
