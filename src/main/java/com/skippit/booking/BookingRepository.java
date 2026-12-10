package com.skippit.booking;

import com.skippit.common.AbstractRepository;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends AbstractRepository<Booking> {
    Page<Booking> findAllByUserId(Long userId, Pageable pageable);
    Optional<Booking> findOneByIdAndUserId(Long id, Long userId);
    Optional<Booking> findByIdAndProductUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findForUpdateById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findForUpdateByIdAndProductUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "0"))
    Optional<Booking> findLockedByIdAndUserId(Long id, Long userId);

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
