package com.skippit.payment;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.TransactionRequest;
import com.braintreegateway.TransactionSearchRequest;
import com.skippit.booking.BookStatus;
import com.skippit.booking.Booking;
import com.skippit.booking.BookingService;
import com.skippit.booking.PaymentStatus;
import com.skippit.common.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

@Service
public class BraintreeService {
    private static final Set<Transaction.Status> UNPAID_STATUSES = EnumSet.of(
            Transaction.Status.AUTHORIZATION_EXPIRED,
            Transaction.Status.FAILED,
            Transaction.Status.GATEWAY_REJECTED,
            Transaction.Status.PROCESSOR_DECLINED,
            Transaction.Status.SETTLEMENT_DECLINED,
            Transaction.Status.VOIDED
    );

    private final Logger logger = LoggerFactory.getLogger(BraintreeService.class);
    private final BraintreeGateway gateway;
    private final BookingService bookingService;

    public BraintreeService(@Lazy BraintreeGateway gateway, BookingService bookingService) {
        this.gateway = gateway;
        this.bookingService = bookingService;
    }

    public String clientToken() {
        return gateway.clientToken().generate();
    }

    @Transactional
    public void checkout(Long userId, Long bookingId, String nonce) {
        Booking booking = lockedCustomerBooking(bookingId, userId);
        if (!isPayable(booking) || booking.getBraintreeId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        bookingService.refuseIfDatesTaken(booking);

        record(booking, findLostSale(booking).orElseGet(() -> sell(booking, nonce)));
    }

    @Transactional
    public void expireUnpaidInstant(Long bookingId, Duration age) {
        Booking booking = bookingService.findUnpaidInstantForUpdate(bookingId).orElse(null);
        if (booking == null) {
            return;
        }
        findLostSale(booking).ifPresentOrElse(
                sale -> record(booking, sale),
                () -> bookingService.expireUnpaidInstant(booking, age)
        );
    }

    private void record(Booking booking, Transaction sale) {
        voidIfRolledBack(sale.getId(), booking.getId());
        booking.setBraintreeId(sale.getId());
        if (booking.awaitsApproval()) {
            return;
        }
        if (sale.getStatus() == Transaction.Status.AUTHORIZED) {
            bookingService.capturePayment(booking);
        }
        booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
        if (booking.getBookStatus() == BookStatus.APPROVAL_PENDING) {
            bookingService.confirmInstant(booking);
        }
    }

    private Optional<Transaction> findLostSale(Booking booking) {
        TransactionSearchRequest request = new TransactionSearchRequest().orderId().is(booking.getId().toString());
        for (Transaction sale : gateway.transaction().search(request)) {
            if (!paysFor(sale, booking)) {
                continue;
            }
            if (sale.getStatus() == Transaction.Status.AUTHORIZING || sale.getStatus() == Transaction.Status.UNRECOGNIZED) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The earlier payment is still being processed, try again");
            }
            return Optional.of(sale);
        }
        return Optional.empty();
    }

    private boolean paysFor(Transaction sale, Booking booking) {
        // databases that share a Braintree account repeat booking ids; the extra day absorbs clock and time zone differences
        Instant earliest = booking.getInsertedAt().minusDays(1).atZone(ZoneId.systemDefault()).toInstant();
        return sale.getType() == Transaction.Type.SALE
                && !UNPAID_STATUSES.contains(sale.getStatus())
                && sale.getRefundIds().isEmpty()
                && sale.getAmount().compareTo(total(booking)) == 0
                && sale.getCreatedAt().toInstant().isAfter(earliest);
    }

    private Transaction sell(Booking booking, String nonce) {
        TransactionRequest request = new TransactionRequest()
                .amount(total(booking))
                .orderId(booking.getId().toString())
                .paymentMethodNonce(nonce)
                .options()
                .submitForSettlement(!booking.awaitsApproval())
                .done();
        Result<Transaction> result = gateway.transaction().sale(request);
        if (!result.isSuccess()) {
            logger.info("Braintree declined the sale for booking {}: {}", booking.getId(), result.getMessage());
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, result.getMessage());
        }
        return result.getTarget();
    }

    private BigDecimal total(Booking booking) {
        return BigDecimal.valueOf(booking.getOffer().getTotal(), 2);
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

    private void voidIfRolledBack(String transactionId, Long bookingId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_UNKNOWN) {
                    logger.error("Commit of booking {} after Braintree transaction {} has an unknown outcome", bookingId, transactionId);
                    return;
                }
                if (status != STATUS_ROLLED_BACK) {
                    return;
                }
                try {
                    Result<Transaction> voided = gateway.transaction().voidTransaction(transactionId);
                    if (!voided.isSuccess()) {
                        logger.error("Could not void Braintree transaction {} of booking {}: {}", transactionId, bookingId, voided.getMessage());
                    }
                }
                catch (RuntimeException e) {
                    logger.error("Could not void Braintree transaction {} of booking {}", transactionId, bookingId, e);
                }
            }
        });
    }
}
