package com.skippit.payment;

import com.skippit.booking.BookStatus;
import com.skippit.booking.Booking;
import com.skippit.booking.BookingService;
import com.skippit.booking.SupplierProgress;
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
import java.time.LocalDateTime;
import java.util.List;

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
        // installed apps still pay each side of a trip, and the first payment already covers both
        if (booking.sharesPayment() && (booking.holdsAuthorizedPayment() || booking.isPaid()) && booking.getBookStatus().canChangeTo(BookStatus.CANCELED)) {
            return;
        }
        if (!booking.isPayable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        List<Booking> sides = booking.paymentSides();
        sides.forEach(bookingService::refuseIfDatesTaken);

        PaymentRequest request = PaymentRequest.of(sides, cardNonce);
        Payment payment = gateway.findEarlier(request)
                .orElseGet(() -> pay(sides.getFirst(), request));
        record(sides, payment);
    }

    @Transactional
    public void expireUnpaidInstant(Long bookingId, Duration age) {
        bookingService.findUnpaidInstantForUpdate(bookingId)
                .ifPresent(booking -> recordEarlierOr(booking, () -> bookingService.expireUnpaidInstant(booking, age)));
    }

    @Transactional
    public void expireUnpaidApproval(Long bookingId) {
        bookingService.findOverduePaymentForUpdate(bookingId)
                .ifPresent(booking -> recordEarlierOr(booking, () -> bookingService.expirePayment(booking)));
    }

    private void recordEarlierOr(Booking booking, Runnable expire) {
        List<Booking> sides = booking.paymentSides();
        gateway.findEarlier(PaymentRequest.of(sides, null)).ifPresentOrElse(payment -> record(sides, payment), expire);
    }

    private Payment pay(Booking booking, PaymentRequest request) {
        if (booking.awaitsApproval() || waitsForSupplier(booking)) {
            return gateway.hold(request);
        }
        return gateway.charge(request);
    }

    private void record(List<Booking> sides, Payment payment) {
        Booking booking = sides.getFirst();
        releaseIfRolledBack(payment.id(), booking.getId());
        for (Booking side : sides) {
            side.setBraintreeId(payment.id());
            side.setPaymentHeldAt(payment.charged() ? null : LocalDateTime.now());
        }
        if (booking.awaitsApproval()) {
            return;
        }
        if (waitsForSupplier(booking)) {
            if (payment.charged()) {
                bookingService.confirmPayment(booking);
            }
            bookingService.requestSupplierWork(yachtSupply.books(booking) ? booking : booking.getCompanion());
            return;
        }
        if (!payment.charged() && !gateway.chargeHeld(payment.id()).isCharged()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not charge the payment");
        }
        bookingService.confirmPayment(booking);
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
