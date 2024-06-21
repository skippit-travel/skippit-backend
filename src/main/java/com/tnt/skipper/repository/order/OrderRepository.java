package com.tnt.skipper.repository.order;

import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.AbstractRepository;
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
public interface OrderRepository extends AbstractRepository<Order> {
    List<Order> findAllByUserId(Long userId);
    Optional<Order> findOneByIdAndUserId(Long id, Long userId);

    @Query("SELECT b FROM #{#entityName} b WHERE b.id = :id AND :user MEMBER OF b.crew.users")
    Optional<Order> findByIdAndCrewUser(@Param("id") Long id, @Param("user") User user);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.bookStatus = :status WHERE e.id = :bookingId AND :user MEMBER OF e.crew.users")
    int updateBookingStatus(@Param("user") User user, @Param("bookingId") Long bookingId, @Param("status") BookStatus status);

    @Query(
        "SELECT b.crew.id, COUNT(b) " +
        "FROM #{#entityName} b " +
        "WHERE b.crew.id IN :crewIds " +
        "AND b.bookStatus = com.tnt.skipper.model.order.BookStatus.APPROVED " +
        "AND b.paymentStatus = com.tnt.skipper.model.order.PaymentStatus.PAYMENT_CONFIRMED " +
        "AND b.to < :currentDate " +
        "GROUP BY b.crew.id"
    )
    List<Object[]> getCompletedBookingCountsForCrews(@Param("crewIds") List<Long> crewIds, @Param("currentDate") LocalDate currentDate);

}
