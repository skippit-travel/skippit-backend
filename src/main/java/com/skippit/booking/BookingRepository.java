package com.skippit.booking;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends AbstractRepository<Booking> {
    Page<Booking> findAllByUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = "product")
    List<Booking> findAllByStatusAndPaymentStatus(Status status, PaymentStatus paymentStatus);
    Optional<Booking> findOneByIdAndUserId(Long id, Long userId);
    Optional<Booking> findByIdAndHostId(Long id, Long hostId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findForUpdateById(Long id);

    @Query("SELECT b.id FROM Booking b LEFT JOIN b.companion c WHERE b.supplierStatus IN :statuses " +
            "OR b.supplierStatus = com.skippit.booking.SupplierProgress.CONFIRMED AND c.bookStatus = com.skippit.booking.BookStatus.APPROVED " +
            "AND c.braintreeId IS NOT NULL AND c.paymentStatus = com.skippit.booking.PaymentStatus.PAYMENT_PENDING " +
            "OR EXISTS (SELECT o.id FROM SupplierOperation o WHERE o.booking = b AND o.state IN (com.skippit.booking.SupplierOperation.State.PENDING, com.skippit.booking.SupplierOperation.State.UNKNOWN)) " +
            "ORDER BY b.id")
    List<Long> findIdsWithSupplierWork(@Param("statuses") Collection<SupplierProgress> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findForUpdateByIdAndHostId(Long id, Long hostId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findForUpdateByIdAndUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "0"))
    @Query("SELECT b FROM #{#entityName} b WHERE (b.id = :id OR b.companion.id = :id) AND b.user.id = :userId ORDER BY b.id")
    List<Booking> lockTripWithoutWaiting(@Param("id") Long id, @Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM #{#entityName} b WHERE b.id = :id OR b.companion.id = :id ORDER BY b.id")
    List<Booking> lockTrip(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM #{#entityName} b WHERE b.braintreeId = :paymentId ORDER BY b.id")
    List<Booking> lockByPayment(@Param("paymentId") String paymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "SELECT other " +
        "FROM #{#entityName} other JOIN #{#entityName} booking ON booking.id = :id " +
        "WHERE (other.product.id = booking.product.id OR other.vessel.id = booking.vessel.id) " +
        "AND other.id <> booking.id " +
        "AND other.status = com.skippit.common.Status.ACTIVE " +
        "AND other.bookStatus IN (com.skippit.booking.BookStatus.APPROVAL_PENDING, com.skippit.booking.BookStatus.APPROVED) " +
        "AND other.from < booking.to " +
        "AND other.to > booking.from"
    )
    List<Booking> findOverlappingForUpdate(@Param("id") Long id);

    @Query(
        "SELECT b " +
        "FROM #{#entityName} b " +
        "WHERE b.vessel.id = :vesselId " +
        "AND b.status = com.skippit.common.Status.ACTIVE " +
        "AND b.bookStatus IN (com.skippit.booking.BookStatus.APPROVAL_PENDING, com.skippit.booking.BookStatus.APPROVED) " +
        "AND b.to > :date"
    )
    List<Booking> findCommitmentsOfVesselEndingAfter(@Param("vesselId") Long vesselId, @Param("date") LocalDate date);

    boolean existsByVesselId(Long vesselId);

    @Query(
        "SELECT b.id " +
        "FROM #{#entityName} b " +
        "WHERE b.status = com.skippit.common.Status.ACTIVE " +
        "AND b.bookStatus = com.skippit.booking.BookStatus.APPROVAL_PENDING " +
        "AND b.paymentStatus = com.skippit.booking.PaymentStatus.PAYMENT_PENDING " +
        "AND (b.requireApproval IS NULL OR b.requireApproval = TRUE) " +
        "AND b.insertedAt <= :latest"
    )
    List<Long> findUnansweredRequestIds(@Param("latest") LocalDateTime latest);

    @Query(
        "SELECT b.id " +
        "FROM #{#entityName} b " +
        "WHERE b.status = com.skippit.common.Status.ACTIVE " +
        "AND b.bookStatus = com.skippit.booking.BookStatus.APPROVAL_PENDING " +
        "AND b.paymentStatus = com.skippit.booking.PaymentStatus.PAYMENT_PENDING " +
        "AND b.requireApproval = FALSE " +
        "AND b.braintreeId IS NULL " +
        "AND b.insertedAt <= :latest"
    )
    List<Long> findUnpaidInstantIds(@Param("latest") LocalDateTime latest);

    @Query(
        "SELECT b.id " +
        "FROM #{#entityName} b " +
        "WHERE b.status = com.skippit.common.Status.ACTIVE " +
        "AND b.bookStatus = com.skippit.booking.BookStatus.APPROVED " +
        "AND b.paymentStatus = com.skippit.booking.PaymentStatus.PAYMENT_PENDING " +
        "AND b.braintreeId IS NULL " +
        "AND b.paymentDueAt <= :now"
    )
    List<Long> findOverduePaymentIds(@Param("now") LocalDateTime now);

    @Query(
        "SELECT b.id " +
        "FROM #{#entityName} b " +
        "WHERE b.refundAmount > 0 " +
        "AND b.refundedAt IS NULL " +
        "AND b.braintreeId IS NOT NULL"
    )
    List<Long> findAwaitingRefundIds();

    @Query(
        "SELECT DISTINCT b.braintreeId " +
        "FROM #{#entityName} b " +
        "WHERE b.paymentStatus = com.skippit.booking.PaymentStatus.PAYMENT_CONFIRMED " +
        "AND b.braintreeId IS NOT NULL " +
        "AND b.paymentSettledAt IS NULL " +
        "AND (b.refundAmount IS NULL OR b.refundAmount < b.offer.total)"
    )
    List<String> findUnsettledPaymentIds();

    @Query(
        "SELECT b.product.id, COUNT(b) " +
        "FROM #{#entityName} b " +
        "WHERE b.product.id IN :productIds " +
        "AND b.bookStatus = com.skippit.booking.BookStatus.APPROVED " +
        "AND b.paymentStatus = com.skippit.booking.PaymentStatus.PAYMENT_CONFIRMED " +
        "AND b.to <= :currentDate " +
        "GROUP BY b.product.id"
    )
    List<Object[]> getCompletedBookingCountsForProducts(@Param("productIds") List<Long> skipperIds, @Param("currentDate") LocalDate currentDate);
}
