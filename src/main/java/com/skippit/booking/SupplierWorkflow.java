package com.skippit.booking;

import com.skippit.booking.SupplierOperation.Kind;
import com.skippit.booking.SupplierOperation.State;
import com.skippit.payment.PaymentGateway;
import com.skippit.payment.PaymentGatewayException;
import com.skippit.payment.PaymentState;
import com.skippit.provider.SupplierBusyException;
import com.skippit.provider.SupplierException;
import com.skippit.provider.SupplierReply;
import com.skippit.provider.SupplierStatus;
import com.skippit.provider.YachtSupply;
import com.skippit.yacht.Operator;
import com.skippit.yacht.Yacht;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

@Service
public class SupplierWorkflow {
    private static final Logger logger = LoggerFactory.getLogger(SupplierWorkflow.class);
    private static final Duration LEASE = Duration.ofMinutes(5);
    private static final int MAX_STEPS = 8;
    private static final DateTimeFormatter MOMENT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final BookingRepository bookings;
    private final SupplierOperationRepository operations;
    private final BookingService bookingService;
    private final YachtSupply supply;
    private final PaymentGateway payments;
    private final TransactionTemplate transaction;
    private final TransactionTemplate reading;
    private final Duration checkEvery;

    public SupplierWorkflow(
            BookingRepository bookings,
            SupplierOperationRepository operations,
            BookingService bookingService,
            YachtSupply supply,
            PaymentGateway payments,
            PlatformTransactionManager transactionManager,
            @Value("${skippit.booking.supplier-recovery.check-interval}") Duration checkEvery
    ) {
        this.checkEvery = checkEvery;
        this.bookings = bookings;
        this.operations = operations;
        this.bookingService = bookingService;
        this.supply = supply;
        this.payments = payments;
        this.transaction = new TransactionTemplate(transactionManager);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.reading = new TransactionTemplate(transactionManager);
        this.reading.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    private enum Action { HOLD, CAPTURE, CONFIRM, RELEASE, COMPANION_CAPTURE, CHECK, RECONCILE }

    private record Plan(Action action, UUID operation, Kind reconciled) {}

    private enum Charge { CAPTURED, DECLINED, PENDING }

    private record Outcome(SupplierReply reply, SupplierException failure, Charge payment) {
        static Outcome of(SupplierReply reply) {
            return new Outcome(reply, null, null);
        }

        static Outcome failed(SupplierException failure) {
            return new Outcome(null, failure, null);
        }

        static Outcome paid(Charge payment) {
            return new Outcome(null, null, payment);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRequested(SupplierWorkRequested event) {
        advance(event.bookingId(), false);
    }

    public void advance(Long bookingId, boolean force) {
        boolean checkDue = force;
        for (int step = 0; step < MAX_STEPS; step++) {
            boolean forced = checkDue;
            checkDue = false;
            try {
                Plan plan = transaction.execute(status -> plan(bookingId, forced));
                if (plan == null) return;
                Outcome outcome = execute(bookingId, plan);
                transaction.executeWithoutResult(status -> record(bookingId, plan, outcome));
            }
            catch (RuntimeException e) {
                logger.error("Supplier work on booking {} failed", bookingId, e);
                return;
            }
        }
    }

    public void recover() {
        for (Long id : bookingService.findOpenSupplierWork()) {
            try {
                advance(id, false);
            }
            catch (RuntimeException e) {
                logger.error("Supplier recovery of booking {} failed", id, e);
            }
        }
    }

    private Plan plan(Long bookingId, boolean force) {
        Booking booking = bookings.findForUpdateById(bookingId).orElse(null);
        if (booking == null || booking.getSupplierStatus() == null || !supply.books(booking)) return null;
        LocalDateTime now = LocalDateTime.now();
        Optional<SupplierOperation> open = operations.findFirstByBookingIdAndStateInOrderByInsertedAtDesc(bookingId, EnumSet.of(State.PENDING, State.UNKNOWN));
        if (open.isPresent()) {
            SupplierOperation operation = open.get();
            boolean busy = operation.getState() == State.PENDING && operation.getUpdatedAt().isAfter(now.minus(LEASE));
            boolean waited = force || operation.getState() == State.PENDING || operation.getUpdatedAt().isBefore(now.minus(checkEvery));
            if (busy || !waited) return null;
            operation.setAttempts(operation.getAttempts() + 1);
            operation.setUpdatedAt(now);
            return new Plan(Action.RECONCILE, operation.getId(), operation.getKind());
        }
        boolean active = booking.getBookStatus() == BookStatus.APPROVED;
        boolean checkDue = force || booking.getSupplierCheckedAt() == null || booking.getSupplierCheckedAt().isBefore(now.minus(checkEvery));
        return switch (booking.getSupplierStatus()) {
            case HOLDING -> active ? start(booking, Kind.HOLD, Action.HOLD, force) : null;
            case RELEASING -> start(booking, Kind.RELEASE, Action.RELEASE, force);
            case CONFIRMING -> !active ? release(booking, force)
                    : booking.isPaid() ? start(booking, Kind.CONFIRM, Action.CONFIRM, force)
                    : chargeable(booking) ? start(booking, Kind.CAPTURE, Action.CAPTURE, force)
                    : checkDue ? new Plan(Action.CHECK, null, null) : null;
            case HELD -> !active ? release(booking, force)
                    : expired(booking, now) ? expire(booking, force)
                    : chargeable(booking) ? start(booking, Kind.CAPTURE, Action.CAPTURE, force)
                    : checkDue ? new Plan(Action.CHECK, null, null) : null;
            case AWAITING_APPROVAL, AWAITING_OPERATOR -> !active ? release(booking, force)
                    : expired(booking, now) ? expire(booking, force)
                    : checkDue ? new Plan(Action.CHECK, null, null) : null;
            case UNCERTAIN, CANCELLATION_REQUESTED -> checkDue ? new Plan(Action.CHECK, null, null) : null;
            case CONFIRMED -> companionCapture(booking, force);
            case RELEASED, FAILED -> null;
        };
    }

    private Plan release(Booking booking, boolean force) {
        booking.setSupplierStatus(SupplierProgress.RELEASING);
        return start(booking, Kind.RELEASE, Action.RELEASE, force);
    }

    private Plan expire(Booking booking, boolean force) {
        booking.setSupplierTask("The supplier's hold expired before the booking was confirmed");
        return start(booking, Kind.RELEASE, Action.RELEASE, force);
    }

    private Plan companionCapture(Booking booking, boolean force) {
        Booking companion = booking.getCompanion();
        if (companion == null || companion.getBookStatus() != BookStatus.APPROVED || !companion.holdsAuthorizedPayment()) return null;
        return start(booking, Kind.COMPANION_CAPTURE, Action.COMPANION_CAPTURE, force);
    }

    private static boolean chargeable(Booking booking) {
        return booking.holdsAuthorizedPayment() && tripAccepted(booking);
    }

    private static boolean tripAccepted(Booking booking) {
        return booking.getCompanion() == null || booking.getCompanion().getBookStatus() == BookStatus.APPROVED;
    }

    private static boolean expired(Booking booking, LocalDateTime now) {
        return booking.getSupplierDeadline() != null && booking.getSupplierDeadline().isBefore(now);
    }

    private Plan start(Booking booking, Kind kind, Action action, boolean force) {
        LocalDateTime now = LocalDateTime.now();
        boolean justFailed = operations.findFirstByBookingIdOrderByInsertedAtDesc(booking.getId())
                .filter(last -> last.getKind() == kind && last.getState() == State.FAILED && last.getUpdatedAt().isAfter(now.minus(checkEvery)))
                .isPresent();
        if (justFailed && !force) return null;
        SupplierOperation operation = operations.save(SupplierOperation.builder()
                .id(UUID.randomUUID())
                .insertedAt(now)
                .updatedAt(now)
                .booking(booking)
                .kind(kind)
                .state(State.PENDING)
                .attempts(1)
                .build());
        return new Plan(action, operation.getId(), null);
    }

    private Outcome execute(Long bookingId, Plan plan) {
        return reading.execute(status -> {
            Booking booking = bookings.findById(bookingId).orElseThrow();
            Kind kind = plan.action() == Action.RECONCILE ? plan.reconciled() : null;
            try {
                return switch (plan.action()) {
                    case HOLD -> Outcome.of(supply.hold(booking));
                    case CONFIRM -> Outcome.of(supply.confirm(booking));
                    case RELEASE -> Outcome.of(supply.release(booking));
                    case CHECK -> Outcome.of(supply.lookup(booking));
                    case CAPTURE -> capture(booking);
                    case COMPANION_CAPTURE -> Outcome.paid(captureOnce(booking.getCompanion().getBraintreeId()));
                    case RECONCILE -> kind == Kind.CAPTURE ? Outcome.paid(charge(payments.state(booking.getBraintreeId())))
                            : kind == Kind.COMPANION_CAPTURE ? Outcome.paid(charge(payments.state(booking.getCompanion().getBraintreeId())))
                            : Outcome.of(supply.lookup(booking));
                };
            }
            catch (SupplierException e) {
                return Outcome.failed(e);
            }
            catch (SupplierBusyException e) {
                return Outcome.failed(SupplierException.busy(e.getReason()));
            }
            catch (RuntimeException e) {
                logger.warn("Supplier step {} of booking {} has an unknown outcome", plan.action(), bookingId, e);
                return Outcome.failed(SupplierException.unknown(e.getClass().getSimpleName() + ": " + e.getMessage()));
            }
        });
    }

    private Outcome capture(Booking booking) {
        SupplierReply held = supply.lookup(booking);
        boolean capturable = held.status() == SupplierStatus.CONFIRMED
                || held.status() == SupplierStatus.HELD && held.canConfirm() && (held.deadline() == null || held.deadline().isAfter(LocalDateTime.now()));
        if (!capturable) return Outcome.of(held);
        return Outcome.paid(captureOnce(booking.getBraintreeId()));
    }

    private Charge captureOnce(String paymentId) {
        try {
            payments.chargeHeld(paymentId);
            return Charge.CAPTURED;
        }
        catch (RuntimeException e) {
            logger.warn("Capture of payment {} failed, reading its state", paymentId, e);
            Charge charge = charge(payments.state(paymentId));
            boolean refused = e instanceof PaymentGatewayException failure && failure.refused();
            return charge == Charge.PENDING && refused ? Charge.DECLINED : charge;
        }
    }

    private static Charge charge(PaymentState state) {
        return switch (state) {
            case CAPTURED -> Charge.CAPTURED;
            case UNPAID -> Charge.DECLINED;
            case AUTHORIZED -> Charge.PENDING;
        };
    }

    private void record(Long bookingId, Plan plan, Outcome outcome) {
        Booking booking = bookings.findForUpdateById(bookingId).orElseThrow();
        SupplierOperation operation = plan.operation() == null ? null : operations.findById(plan.operation()).orElseThrow();
        LocalDateTime now = LocalDateTime.now();
        if (operation != null) operation.setUpdatedAt(now);
        Kind kind = operation == null ? null : operation.getKind();
        if (outcome.failure() != null) {
            failed(booking, operation, plan, outcome.failure());
            return;
        }
        if (outcome.reply() != null) {
            booking.setSupplierCheckedAt(now);
            booking.setSupplierEvidence(outcome.reply().evidence());
        }
        if (plan.action() == Action.CHECK) {
            observe(booking, outcome.reply());
            return;
        }
        switch (kind) {
            case HOLD -> {
                SupplierReply reply = outcome.reply();
                boolean placed = reply.holds() || reply.status() == SupplierStatus.CONFIRMED;
                operation.setState(placed ? State.SUCCEEDED : State.FAILED);
                if (placed) observe(booking, reply);
                else if (booking.getBookStatus() != BookStatus.APPROVED) released(booking);
                else if (reply.status() == SupplierStatus.RELEASED) close(booking, "The supplier released the hold");
                else booking.setSupplierStatus(SupplierProgress.HOLDING);
            }
            case CAPTURE -> {
                if (outcome.payment() == null) {
                    operation.setState(State.FAILED);
                    operation.setDetail("The hold could not be captured: " + outcome.reply().status());
                    observe(booking, outcome.reply());
                    return;
                }
                captured(booking, operation, outcome.payment());
            }
            case CONFIRM -> {
                SupplierStatus status = outcome.reply().status();
                if (status == SupplierStatus.CONFIRMED) {
                    operation.setState(State.SUCCEEDED);
                    observe(booking, outcome.reply());
                }
                else if (outcome.reply().holds()) {
                    operation.setState(State.FAILED);
                    observe(booking, outcome.reply());
                }
                else {
                    operation.setState(State.FAILED);
                    close(booking, "The supplier did not confirm the booking: " + status);
                }
            }
            case RELEASE -> {
                SupplierStatus status = outcome.reply().status();
                if (status == SupplierStatus.CONFIRMED) {
                    operation.setState(State.FAILED);
                    booking.setSupplierStatus(SupplierProgress.CANCELLATION_REQUESTED);
                    booking.setSupplierTask(task("Ask %s to cancel reservation %s, then acknowledge the cancellation here", booking, outcome.reply()));
                }
                else if (outcome.reply().holds()) {
                    operation.setState(State.FAILED);
                    booking.setSupplierStatus(SupplierProgress.RELEASING);
                }
                else {
                    operation.setState(State.SUCCEEDED);
                    released(booking);
                }
            }
            case COMPANION_CAPTURE -> {
                Booking companion = booking.getCompanion();
                operation.setState(outcome.payment() == Charge.CAPTURED ? State.SUCCEEDED : State.FAILED);
                if (outcome.payment() == Charge.CAPTURED && companion.getBookStatus() != BookStatus.APPROVED) {
                    bookingService.refundLateCapture(companion);
                }
                else if (outcome.payment() == Charge.CAPTURED) {
                    companion.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
                }
                else if (outcome.payment() == Charge.PENDING) {
                    operation.setDetail("The skipper's payment is still authorized; recovery retries the capture");
                }
                else {
                    bookingService.releaseAuthorization(companion);
                }
            }
        }
    }

    private void captured(Booking booking, SupplierOperation operation, Charge payment) {
        boolean active = booking.getBookStatus() == BookStatus.APPROVED;
        operation.setState(payment == Charge.CAPTURED ? State.SUCCEEDED : State.FAILED);
        if (payment == Charge.CAPTURED && !active) {
            bookingService.refundLateCapture(booking);
            return;
        }
        if (payment == Charge.CAPTURED) {
            booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            booking.setSupplierStatus(SupplierProgress.CONFIRMING);
            return;
        }
        if (payment == Charge.PENDING) {
            operation.setDetail("The payment is still authorized; recovery retries the capture");
            if (active) booking.setSupplierTask("The card could not be charged yet; recovery retries while the authorization lasts");
            return;
        }
        operation.setDetail("The card could not be charged: " + payment);
        bookingService.releaseAuthorization(booking);
        if (active) booking.setSupplierTask(task("The card could not be charged; the customer can pay again before %s", booking, null));
    }

    private void failed(Booking booking, SupplierOperation operation, Plan plan, SupplierException failure) {
        if (operation == null) {
            booking.setSupplierCheckedAt(LocalDateTime.now());
            booking.setSupplierEvidence("Check failed: " + failure.getMessage());
            return;
        }
        operation.setDetail(failure.getMessage());
        if (failure.kind() == SupplierException.Kind.BUSY) {
            if (plan.action() != Action.RECONCILE) operation.setState(State.FAILED);
            else if (operation.getState() == State.PENDING) operation.setUpdatedAt(LocalDateTime.now().minus(LEASE));
            return;
        }
        if (failure.kind() == SupplierException.Kind.UNKNOWN) {
            operation.setState(State.UNKNOWN);
            if (EnumSet.of(Kind.HOLD, Kind.CAPTURE, Kind.CONFIRM).contains(operation.getKind())) {
                booking.setSupplierStatus(SupplierProgress.UNCERTAIN);
            }
            booking.setSupplierTask("No clear answer from the supplier for " + operation.getKind().name().toLowerCase()
                    + "; the dates stay blocked while recovery checks by known ids. Last error: " + failure.getMessage());
            return;
        }
        operation.setState(State.FAILED);
        if (plan.action() == Action.RECONCILE) {
            booking.setSupplierEvidence("Lookup refused: " + failure.getMessage());
            return;
        }
        switch (operation.getKind()) {
            case HOLD, CONFIRM -> {
                booking.setSupplierTask("The supplier refused: " + failure.getMessage());
                booking.setSupplierStatus(SupplierProgress.RELEASING);
            }
            case RELEASE -> booking.setSupplierTask("The supplier refused the release: " + failure.getMessage());
            default -> booking.setSupplierTask(failure.getMessage());
        }
    }

    private void observe(Booking booking, SupplierReply reply) {
        boolean active = booking.getBookStatus() == BookStatus.APPROVED;
        booking.setSupplierDeadline(reply.deadline());
        switch (reply.status()) {
            case NEEDS_APPROVAL -> {
                if (!active) {
                    booking.setSupplierStatus(SupplierProgress.RELEASING);
                    return;
                }
                booking.setSupplierStatus(SupplierProgress.AWAITING_APPROVAL);
                booking.setSupplierTask(task("Ask %s to approve option %s before %s", booking, reply));
            }
            case HELD -> {
                if (!active) {
                    booking.setSupplierStatus(SupplierProgress.RELEASING);
                    return;
                }
                if (!reply.canConfirm()) {
                    booking.setSupplierStatus(SupplierProgress.AWAITING_OPERATOR);
                    booking.setSupplierTask(task("The supplier does not let agencies confirm this boat: ask %s to turn option %s into a booking before %s", booking, reply));
                    return;
                }
                booking.setSupplierStatus(booking.isPaid() ? SupplierProgress.CONFIRMING : SupplierProgress.HELD);
                booking.setSupplierTask(!tripAccepted(booking) ? task("Waiting for the skipper's answer; option %2$s holds the boat until %3$s", booking, reply)
                        : booking.isPaid() || booking.holdsAuthorizedPayment() ? null
                        : task("Waiting for the customer's payment; option %2$s holds the boat until %3$s", booking, reply));
            }
            case CONFIRMED -> {
                if (!active) {
                    boolean acknowledged = booking.getSupplierCancellationAcknowledgedAt() != null;
                    booking.setSupplierStatus(SupplierProgress.CANCELLATION_REQUESTED);
                    booking.setSupplierTask(acknowledged
                            ? task("The operator's cancellation is acknowledged, but the supplier still shows reservation %2$s", booking, reply)
                            : task("Ask %s to cancel reservation %s, then acknowledge the cancellation here", booking, reply));
                    return;
                }
                if (booking.isPaid()) confirmed(booking);
                else booking.setSupplierStatus(SupplierProgress.CONFIRMING);
            }
            case RELEASED -> {
                if (active) close(booking, "The supplier released the hold");
                else released(booking);
            }
            case UNCONFIRMED -> {
                if (!active) released(booking);
                else if (booking.getSupplierStatus() == SupplierProgress.UNCERTAIN || booking.getSupplierStatus() == SupplierProgress.HOLDING) {
                    booking.setSupplierStatus(SupplierProgress.HOLDING);
                }
                else close(booking, "The supplier no longer holds the boat");
            }
        }
    }

    private void confirmed(Booking booking) {
        booking.setSupplierStatus(SupplierProgress.CONFIRMED);
        booking.setSupplierTask(null);
        booking.setSupplierDeadline(null);
    }

    private void released(Booking booking) {
        if (booking.getBookStatus() == BookStatus.APPROVED) {
            close(booking, booking.getSupplierTask() != null ? booking.getSupplierTask() : "The supplier released the hold");
            return;
        }
        booking.setSupplierStatus(SupplierProgress.RELEASED);
        booking.setSupplierTask(null);
        booking.setSupplierDeadline(null);
    }

    private void close(Booking booking, String reason) {
        bookingService.closeForSupplier(booking, reason);
    }

    private static String task(String template, Booking booking, SupplierReply reply) {
        Operator operator = booking.getProduct() instanceof Yacht yacht ? yacht.getOperator() : null;
        String who = operator == null ? "the operator" : operator.getName() + (operator.getPhone() == null ? "" : " (" + operator.getPhone() + ")");
        String reference = reply == null || reply.reference() == null ? "?" : reply.reference();
        LocalDateTime deadline = reply != null && reply.deadline() != null ? reply.deadline() : booking.getSupplierDeadline();
        return template.formatted(who, reference, deadline == null ? "its deadline" : MOMENT.format(deadline));
    }
}
