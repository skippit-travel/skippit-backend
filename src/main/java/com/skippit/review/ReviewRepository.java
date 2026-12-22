package com.skippit.review;

import com.skippit.common.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ReviewRepository extends AbstractRepository<Review> {
    boolean existsByBookingId(Long bookingId);
    Optional<Review> findByBookingId(Long bookingId);
    List<Review> findAllByBookingProductIdOrderByInsertedAtDesc(Long productId);

    @Query("SELECT e.booking.id FROM #{#entityName} e WHERE e.booking.id IN :bookingIds")
    Set<Long> findReviewedBookingIds(@Param("bookingIds") Collection<Long> bookingIds);
}
