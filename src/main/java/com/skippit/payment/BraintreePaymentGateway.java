package com.skippit.payment;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.TransactionRequest;
import com.braintreegateway.TransactionSearchRequest;
import com.braintreegateway.exceptions.BraintreeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

@Component
public class BraintreePaymentGateway implements PaymentGateway {
    private static final Set<Transaction.Status> UNPAID_STATUSES = EnumSet.of(
            Transaction.Status.AUTHORIZATION_EXPIRED,
            Transaction.Status.FAILED,
            Transaction.Status.GATEWAY_REJECTED,
            Transaction.Status.PROCESSOR_DECLINED,
            Transaction.Status.SETTLEMENT_DECLINED,
            Transaction.Status.VOIDED
    );

    private final Logger logger = LoggerFactory.getLogger(BraintreePaymentGateway.class);
    private final BraintreeGateway gateway;

    private static final Set<Transaction.Status> CAPTURED_STATUSES = EnumSet.of(
            Transaction.Status.SUBMITTED_FOR_SETTLEMENT,
            Transaction.Status.SETTLING,
            Transaction.Status.SETTLEMENT_PENDING,
            Transaction.Status.SETTLEMENT_CONFIRMED
    );

    public BraintreePaymentGateway(@Lazy BraintreeGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String clientToken() {
        return gateway.clientToken().generate();
    }

    @Override
    public Optional<Payment> findEarlier(PaymentRequest request) {
        for (Transaction sale : salesOf(request.bookingId().toString())) {
            if (!paysFor(sale, request)) {
                continue;
            }
            if (sale.getStatus() == Transaction.Status.AUTHORIZING || sale.getStatus() == Transaction.Status.UNRECOGNIZED) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The earlier payment is still being processed, try again");
            }
            return Optional.of(payment(sale));
        }
        return Optional.empty();
    }

    @Override
    public Payment hold(PaymentRequest request) {
        return sell(request, false);
    }

    @Override
    public Payment charge(PaymentRequest request) {
        return sell(request, true);
    }

    @Override
    public PaymentState chargeHeld(String paymentId) {
        try {
            succeed("charge", paymentId, () -> gateway.transaction().submitForSettlement(paymentId));
            return PaymentState.CAPTURED;
        }
        catch (PaymentGatewayException e) {
            PaymentState state = state(paymentId);
            return state == PaymentState.AUTHORIZED && e.refused() ? PaymentState.UNPAID : state;
        }
    }

    @Override
    public void release(String paymentId) {
        succeed("release", paymentId, () -> gateway.transaction().voidTransaction(paymentId));
    }

    @Override
    public boolean wasRefused(String paymentId) {
        Transaction.Status status = find(paymentId).getStatus();
        return UNPAID_STATUSES.contains(status) && status != Transaction.Status.VOIDED;
    }

    @Override
    public boolean refundOnce(String paymentId, int amount) {
        Transaction sale = find(paymentId);
        BigDecimal missing = euros(amount).subtract(refundedAmount(sale));
        if (UNPAID_STATUSES.contains(sale.getStatus()) || missing.signum() <= 0) {
            return true;
        }
        if (sale.getStatus() == Transaction.Status.SETTLED || sale.getStatus() == Transaction.Status.SETTLING) {
            succeed("refund", paymentId, () -> gateway.transaction().refund(paymentId, missing));
            return true;
        }
        if (sale.getStatus() == Transaction.Status.SUBMITTED_FOR_SETTLEMENT && sale.getAmount().compareTo(missing) == 0) {
            release(paymentId);
            return true;
        }
        return false;
    }

    @Override
    public PaymentState state(String paymentId) {
        Transaction.Status status = find(paymentId).getStatus();
        if (status == Transaction.Status.AUTHORIZED) return PaymentState.AUTHORIZED;
        if (UNPAID_STATUSES.contains(status)) return PaymentState.UNPAID;
        if (CAPTURED_STATUSES.contains(status)) return PaymentState.CAPTURED;
        if (status == Transaction.Status.SETTLED) return PaymentState.SETTLED;
        throw failure("read", paymentId, "status " + status, null);
    }

    private List<Transaction> salesOf(String orderId) {
        List<Transaction> sales = new ArrayList<>();
        try {
            gateway.transaction().search(new TransactionSearchRequest().orderId().is(orderId)).forEach(sales::add);
            return sales;
        }
        catch (BraintreeException e) {
            throw failure("search", "of order " + orderId, e.toString(), e);
        }
    }

    private Transaction find(String paymentId) {
        try {
            return gateway.transaction().find(paymentId);
        }
        catch (BraintreeException e) {
            throw failure("find", paymentId, e.toString(), e);
        }
    }

    private BigDecimal refundedAmount(Transaction sale) {
        return sale.getRefundIds().stream()
                .map(this::find)
                .filter(refund -> !UNPAID_STATUSES.contains(refund.getStatus()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean paysFor(Transaction sale, PaymentRequest request) {
        // databases that share a Braintree account repeat booking ids; the extra day absorbs clock and time zone differences
        Instant earliest = request.bookedAt().minusDays(1).atZone(ZoneId.systemDefault()).toInstant();
        return sale.getType() == Transaction.Type.SALE
                && !UNPAID_STATUSES.contains(sale.getStatus())
                && !sale.getId().equals(request.failedPaymentId())
                && sale.getRefundIds().isEmpty()
                && sale.getAmount().compareTo(euros(request.amount())) == 0
                && sale.getCreatedAt().toInstant().isAfter(earliest);
    }

    private Payment sell(PaymentRequest request, boolean charge) {
        TransactionRequest sale = new TransactionRequest()
                .amount(euros(request.amount()))
                .orderId(request.bookingId().toString())
                .paymentMethodNonce(request.cardNonce())
                .options()
                .submitForSettlement(charge)
                .done();
        Result<Transaction> result = gateway.transaction().sale(sale);
        if (!result.isSuccess()) {
            logger.info("Braintree declined the sale for booking {}: {}", request.bookingId(), result.getMessage());
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, result.getMessage());
        }
        return payment(result.getTarget());
    }

    private Payment payment(Transaction sale) {
        return new Payment(sale.getId(), sale.getStatus() != Transaction.Status.AUTHORIZED);
    }

    private void succeed(String action, String paymentId, Supplier<Result<Transaction>> call) {
        Result<Transaction> result;
        try {
            result = call.get();
        }
        catch (BraintreeException e) {
            throw failure(action, paymentId, e.toString(), e);
        }
        if (!result.isSuccess()) {
            throw failure(action, paymentId, result.getMessage(), null);
        }
    }

    private PaymentGatewayException failure(String action, String paymentId, String reason, BraintreeException cause) {
        logger.warn("Could not {} Braintree transaction {}: {}", action, paymentId, reason);
        return new PaymentGatewayException("Could not " + action + " the payment", cause, cause == null);
    }

    private BigDecimal euros(int cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
