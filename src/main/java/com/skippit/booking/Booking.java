package com.skippit.booking;

import com.skippit.common.BaseModel;
import com.skippit.common.Status;
import com.skippit.location.Place;
import com.skippit.messaging.Conversation;
import com.skippit.payment.Payout;
import com.skippit.product.Product;
import com.skippit.product.ProductType;
import com.skippit.provider.OperatorBase;
import com.skippit.provider.PriceBreakdown;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import org.hibernate.annotations.Type;
import com.skippit.user.User;
import com.skippit.yacht.Vessel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "skp_booking",
    indexes = {
        @Index(columnList = "id", name = "booking_id_idx"),
        @Index(columnList = "user_fk", name = "booking_user_fk_idx"),
        @Index(columnList = "product_fk", name = "booking_product_fk_idx")
    })
public class Booking extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "product")
    private ProductType productType;

    @Enumerated(EnumType.STRING)
    @Column(name = "book_status")
    private BookStatus bookStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus;

    @Column(name = "date_from")
    private LocalDate from;

    @Column(name = "date_to")
    private LocalDate to;

    @Column(name = "guests")
    private Integer guests;

    @ManyToOne
    @JoinColumn(name = "departure_fk")
    private Place departure;

    @ManyToOne
    @JoinColumn(name = "return_fk")
    private Place returnPoint;

    @ManyToOne
    @JoinColumn(name = "vessel_fk")
    private Vessel vessel;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_fk")
    private Quote quote;

    @ManyToOne
    @JoinColumn(name = "booking_connection_fk")
    private ProviderConnection bookingConnection;

    @Builder.Default
    @Column(name = "currency")
    private String currency = Quote.CURRENCY;

    @Embedded
    private Offer offer = new Offer();

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;

    @ManyToOne
    @JoinColumn(name = "product_fk")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "host_fk")
    private User host;

    @Column(name = "braintree_id")
    private String braintreeId;

    @Column(name = "payment_held_at")
    private LocalDateTime paymentHeldAt;

    @Column(name = "payment_due_at")
    private LocalDateTime paymentDueAt;

    @Column(name = "failed_braintree_id")
    private String failedBraintreeId;

    @Column(name = "payment_settled_at")
    private LocalDateTime paymentSettledAt;

    @Column(name = "refund_amount")
    private Integer refundAmount;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "require_approval")
    private Boolean requireApproval;

    @Column(name = "is_high_season")
    private Boolean isHighSeason;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_fk", referencedColumnName = "id")
    private Conversation conversation;

    @Column(name = "message")
    private String message;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "companion_fk")
    private Booking companion;

    @Embedded
    private Cancellation cancellation = new Cancellation();

    @Embedded
    private Payout payout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_fk")
    private OperatorBase base;

    @Column(name = "check_in_time")
    private LocalTime checkInTime;

    @Column(name = "check_out_time")
    private LocalTime checkOutTime;

    @Type(JsonType.class)
    @Column(name = "breakdown", columnDefinition = "jsonb")
    private PriceBreakdown breakdown;

    @Enumerated(EnumType.STRING)
    @Column(name = "supplier_status")
    private SupplierProgress supplierStatus;

    @Column(name = "supplier_deadline")
    private LocalDateTime supplierDeadline;

    @Column(name = "supplier_task")
    private String supplierTask;

    @Column(name = "supplier_evidence")
    private String supplierEvidence;

    @Column(name = "supplier_checked_at")
    private LocalDateTime supplierCheckedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_cancellation_acknowledged_by_fk")
    private User supplierCancellationAcknowledgedBy;

    @Column(name = "supplier_cancellation_acknowledged_at")
    private LocalDateTime supplierCancellationAcknowledgedAt;

    public BookingConfirmation confirmation() {
        return supplierStatus == null ? null : supplierStatus.confirmation();
    }

    public boolean isApprovedOrPaid() {
        return bookStatus == BookStatus.APPROVED || paymentStatus == PaymentStatus.PAYMENT_CONFIRMED || braintreeId != null;
    }

    public boolean holdsAuthorizedPayment() {
        return braintreeId != null && paymentStatus == PaymentStatus.PAYMENT_PENDING;
    }

    public static int total(List<Booking> bookings) {
        return bookings.stream().mapToInt(booking -> booking.offer.getTotal()).sum();
    }

    public boolean sharesPayment() {
        return companion != null && braintreeId != null && braintreeId.equals(companion.braintreeId);
    }

    public List<Booking> paymentSides() {
        boolean together = sharesPayment() || companion != null && isPayable() && companion.isPayable();
        return together ? Stream.of(this, companion).sorted(Comparator.comparing(Booking::getId)).toList() : List.of(this);
    }

    public boolean isPaid() {
        return paymentStatus == PaymentStatus.PAYMENT_CONFIRMED;
    }

    public boolean isPaidAndEnded(LocalDate today) {
        return isPaid() && to.isBefore(today);
    }

    public Instant paymentDueMoment() {
        return paymentDueAt == null || !isPayable() ? null : paymentDueAt.atZone(ZoneId.systemDefault()).toInstant();
    }

    public boolean isPaymentOverdue(LocalDateTime now) {
        return isPayable() && bookStatus == BookStatus.APPROVED && paymentDueAt != null && !paymentDueAt.isAfter(now);
    }

    public boolean awaitsSettlement() {
        boolean returnsWholePayment = paymentSides().stream()
                .allMatch(side -> side.refundAmount != null && side.refundAmount >= side.offer.getTotal());
        return isPaid() && braintreeId != null && paymentSettledAt == null && !returnsWholePayment;
    }

    public boolean awaitsRefund() {
        return braintreeId != null && refundAmount != null && refundAmount > 0 && refundedAt == null && !awaitsSettlement();
    }

    public int customerRefund(LocalDate today) {
        return cancellation == null ? offer.getTotal() : cancellation.refund(offer.getTotal(), today);
    }

    public int ownerShare() {
        return isPaid() ? (int) ((long) offer.getAmount() * keptPayment() / offer.getTotal()) : 0;
    }

    private int keptPayment() {
        if (bookStatus != BookStatus.REJECTED && bookStatus != BookStatus.CANCELED) {
            return offer.getTotal();
        }
        return refundAmount == null ? 0 : offer.getTotal() - refundAmount;
    }

    public boolean isUnansweredRequest() {
        return isPendingRequest() && paymentStatus == PaymentStatus.PAYMENT_PENDING;
    }

    public List<BookingAction> actionsFor(Long viewerId, LocalDate today, boolean reviewed) {
        List<BookingAction> actions = new ArrayList<>();
        if (user.getId().equals(viewerId)) {
            if (isPayable()) actions.add(BookingAction.PAY);
            if (isCancelableByCustomer(today)) actions.add(BookingAction.CANCEL);
            if (!reviewed && isCompletedSkipperTrip(today)) actions.add(BookingAction.REVIEW);
        }
        else if (isHostedBy(viewerId)) {
            if (awaitsHostDecision()) actions.addAll(List.of(BookingAction.APPROVE, BookingAction.REJECT));
            if (isCancelableByHost(today)) actions.add(BookingAction.CANCEL);
        }
        return actions;
    }

    public boolean isHostedBy(Long userId) {
        return host != null && host.getId().equals(userId);
    }

    public User payee() {
        return bookingConnection == null || bookingConnection.getProvider() == ProviderType.LOCAL ? host : null;
    }

    public List<BookingAction> adminActions(boolean hasSupplierWork) {
        List<BookingAction> actions = new ArrayList<>();
        if (awaitsHostDecision()) actions.addAll(List.of(BookingAction.APPROVE, BookingAction.REJECT));
        if (hasSupplierWork) actions.add(BookingAction.SUPPLIER_CHECK);
        if (awaitsCancellationAcknowledgement()) actions.add(BookingAction.ACKNOWLEDGE_CANCELLATION);
        return actions;
    }

    public boolean awaitsCancellationAcknowledgement() {
        return supplierStatus == SupplierProgress.CANCELLATION_REQUESTED && supplierCancellationAcknowledgedAt == null;
    }

    public boolean isPayable() {
        return getStatus() == Status.ACTIVE
                && paymentStatus == PaymentStatus.PAYMENT_PENDING
                && braintreeId == null
                && (bookStatus == BookStatus.APPROVAL_PENDING || bookStatus == BookStatus.APPROVED);
    }

    public boolean awaitsHostDecision() {
        return bookStatus == BookStatus.APPROVAL_PENDING && !isUnpaidInstant();
    }

    public boolean isCancelableByHost(LocalDate today) {
        return bookStatus.canChangeTo(BookStatus.CANCELED) && !isPaidAndEnded(today);
    }

    public boolean isCancelableByCustomer(LocalDate today) {
        return bookStatus.canChangeTo(BookStatus.CANCELED) && from.isAfter(today);
    }

    public boolean isCompletedSkipperTrip(LocalDate today) {
        return productType == ProductType.SKIPPER
                && bookStatus == BookStatus.APPROVED
                && paymentStatus == PaymentStatus.PAYMENT_CONFIRMED
                && !to.isAfter(today);
    }

    public boolean isUndecidedTrip() {
        return isOpenTrip() && (bookStatus == BookStatus.APPROVAL_PENDING || companion.bookStatus == BookStatus.APPROVAL_PENDING);
    }

    public boolean endsWithCompanion() {
        return isUndecidedTrip() || isOpenTrip() && isUnpaidTogether();
    }

    private boolean isUnpaidTogether() {
        return sharesPayment() ? holdsAuthorizedPayment() : paymentDueAt != null && isPayable() && companion.isPayable();
    }

    private boolean isOpenTrip() {
        return companion != null && bookStatus.canChangeTo(BookStatus.CANCELED) && companion.bookStatus.canChangeTo(BookStatus.CANCELED);
    }

    public boolean awaitsApproval() {
        return isPendingRequest() || isUndecidedTrip();
    }

    private boolean isPendingRequest() {
        return bookStatus == BookStatus.APPROVAL_PENDING && !isInstant();
    }

    public boolean isInstant() {
        return Boolean.FALSE.equals(requireApproval);
    }

    public boolean isUnpaidInstant() {
        return isInstant() && bookStatus == BookStatus.APPROVAL_PENDING && paymentStatus == PaymentStatus.PAYMENT_PENDING && braintreeId == null;
    }
}
