package com.skippit.repository.book;

import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.user.User;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface BookingRepository extends AbstractRepository<Booking> {
    Page<Booking> findAllByUserId(Long userId, Pageable pageable);
    Optional<Booking> findOneByIdAndUserId(Long id, Long userId);

    @Query("SELECT b FROM #{#entityName} b WHERE b.id = :id AND :user MEMBER OF b.crew.users")
    Optional<Booking> findByIdAndCrewUser(@Param("id") Long id, @Param("user") User user);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.bookStatus = :status WHERE e.id = :bookingId AND :user MEMBER OF e.crew.users")
    int updateBookingStatus(@Param("user") User user, @Param("bookingId") Long bookingId, @Param("status") BookStatus status);

    @Query(
        "SELECT b.crew.id, COUNT(b) " +
        "FROM #{#entityName} b " +
        "WHERE b.crew.id IN :crewIds " +
        "AND b.bookStatus = com.skippit.model.book.BookStatus.APPROVED " +
        "AND b.paymentStatus = com.skippit.model.book.PaymentStatus.PAYMENT_CONFIRMED " +
        "AND b.to < :currentDate " +
        "GROUP BY b.crew.id"
    )
    List<Object[]> getCompletedBookingCountsForCrews(@Param("crewIds") List<Long> crewIds, @Param("currentDate") LocalDate currentDate);

}
