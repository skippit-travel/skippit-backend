package com.skippit.payment;

import com.skippit.booking.BookStatus;
import com.skippit.booking.Booking;
import com.skippit.booking.BookingService;
import com.skippit.booking.PaymentStatus;
import com.skippit.booking.SupplierProgress;
import com.skippit.common.Status;
import com.skippit.provider.YachtSupply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Service
public class CheckoutService {
    private final Logger logger = LoggerFactory.getLogger(CheckoutService.class);
    private final PaymentGateway gateway;
    private final BookingService bookingService;
    private final YachtSupply yachtSupply;

    public CheckoutService(PaymentGateway gateway, BookingService bookingService, YachtSupply yachtSupply) {
        this.gateway = gateway;
        this.bookingService = bookingService;
        this.yachtSupply = yachtSupply;
    }

    public String clientToken() {
        return gateway.clientToken();
    }

    @Transactional
    public void checkout(Long userId, Long bookingId, String cardNonce) {
        Booking booking = lockedCustomerBooking(bookingId, userId);
        if (!isPayable(booking) || booking.getBraintreeId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        bookingService.refuseIfDatesTaken(booking);

        PaymentRequest request = PaymentRequest.of(booking, cardNonce);
        Payment payment = gateway.findEarlier(request)
                .orElseGet(() -> pay(booking, request));
        record(booking, payment);
    }

    @Transactional
    public void expireUnpaidInstant(Long bookingId, Duration age) {
        Booking booking = bookingService.findUnpaidInstantForUpdate(bookingId).orElse(null);
        if (booking == null) {
            return;
        }
        gateway.findEarlier(PaymentRequest.of(booking, null)).ifPresentOrElse(
                payment -> record(booking, payment),
                () -> bookingService.expireUnpaidInstant(booking, age)
        );
    }

    private Payment pay(Booking booking, PaymentRequest request) {
        if (booking.awaitsApproval() || waitsForSupplier(booking)) {
            return gateway.hold(request);
        }
        return gateway.charge(request);
    }

    private void record(Booking booking, Payment payment) {
        releaseIfRolledBack(payment.id(), booking.getId());
        booking.setBraintreeId(payment.id());
        if (booking.awaitsApproval()) {
            return;
        }
        if (waitsForSupplier(booking)) {
            if (payment.charged()) {
                booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            }
            bookingService.requestSupplierWork(yachtSupply.books(booking) ? booking : booking.getCompanion());
            return;
        }
        if (!payment.charged()) {
            gateway.chargeHeld(payment.id());
        }
        booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
        if (booking.getBookStatus() == BookStatus.APPROVAL_PENDING) {
            bookingService.confirmInstant(booking);
        }
    }

    private boolean waitsForSupplier(Booking booking) {
        Booking companion = booking.getCompanion();
        return yachtSupply.books(booking)
                || companion != null && yachtSupply.books(companion) && companion.getSupplierStatus() != SupplierProgress.CONFIRMED;
    }

    private Booking lockedCustomerBooking(Long bookingId, Long userId) {
        try {
            return bookingService.findLockedForCustomer(bookingId, userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        }
        catch (PessimisticLockingFailureException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The booking is being updated, try again");
        }
    }

    private boolean isPayable(Booking booking) {
        return booking.getStatus() == Status.ACTIVE
                && booking.getPaymentStatus() == PaymentStatus.PAYMENT_PENDING
                && (booking.getBookStatus() == BookStatus.APPROVAL_PENDING || booking.getBookStatus() == BookStatus.APPROVED);
    }

    private void releaseIfRolledBack(String paymentId, Long bookingId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_UNKNOWN) {
                    logger.error("Commit of booking {} after payment {} has an unknown outcome", bookingId, paymentId);
                    return;
                }
                if (status != STATUS_ROLLED_BACK) {
                    return;
                }
                try {
                    gateway.release(paymentId);
                }
                catch (RuntimeException e) {
                    logger.error("Could not release payment {} of booking {}", paymentId, bookingId, e);
                }
            }
        });
    }
}
