package com.skippit.payment;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.TransactionRequest;
import com.skippit.booking.BookStatus;
import com.skippit.booking.Booking;
import com.skippit.booking.BookingService;
import com.skippit.booking.PaymentStatus;
import com.skippit.common.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class BraintreeService {
    private final Logger logger = LoggerFactory.getLogger(BraintreeService.class);
    private final BraintreeProperties properties;
    private final BookingService bookingService;
    private BraintreeGateway gateway;

    public BraintreeService(BraintreeProperties properties, BookingService bookingService) {
        this.properties = properties;
        this.bookingService = bookingService;
    }

    public String clientToken() {
        return gateway().clientToken().generate();
    }

    @Transactional
    public Result<Transaction> checkout(Long userId, Long bookingId, String nonce, boolean settle) {
        Booking booking = lockedCustomerBooking(bookingId, userId);
        if (!isPayable(booking) || booking.getBraintreeId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        TransactionRequest request = new TransactionRequest()
                .amount(BigDecimal.valueOf(booking.getOffer().getTotal(), 2))
                .orderId(booking.getId().toString())
                .paymentMethodNonce(nonce)
                .options()
                .submitForSettlement(settle)
                .done();
        Result<Transaction> result = gateway().transaction().sale(request);
        if (!result.isSuccess()) {
            logger.info("Braintree declined the sale for booking {}: {}", bookingId, result.getMessage());
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, result.getMessage());
        }

        String transactionId = result.getTarget().getId();
        voidIfRolledBack(transactionId, bookingId);
        booking.setBraintreeId(transactionId);
        if (settle) {
            booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
        }
        return result;
    }

    @Transactional
    public void settle(Long userId, Long bookingId) {
        Booking booking = lockedCustomerBooking(bookingId, userId);
        if (!isPayable(booking) || booking.getBraintreeId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        Result<Transaction> result = gateway().transaction().submitForSettlement(booking.getBraintreeId());
        if (!result.isSuccess()) {
            logger.info("Braintree refused to settle transaction {} of booking {}: {}", booking.getBraintreeId(), bookingId, result.getMessage());
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, result.getMessage());
        }
        booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
    }

    private synchronized BraintreeGateway gateway() {
        if (gateway == null) {
            gateway = new BraintreeGateway(
                    properties.gatewayEnvironment(),
                    properties.merchantId(),
                    properties.publicKey(),
                    properties.privateKey()
            );
        }
        return gateway;
    }

    private Booking lockedCustomerBooking(Long bookingId, Long userId) {
        try {
            return bookingService.findLockedForCustomer(bookingId, userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        }
        catch (PessimisticLockingFailureException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another payment of this booking is in progress");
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
                    Result<Transaction> voided = gateway().transaction().voidTransaction(transactionId);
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
