package com.skippit.repository.availability;

import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.product.BookingManagerSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface AvailabilityDateRepository extends JpaRepository<AvailabilityDate, Long>, JpaSpecificationExecutor<AvailabilityDate>, QuerydslPredicateExecutor<AvailabilityDate> {
    @Modifying
    @Query(value =
            "DELETE FROM #{#entityName} " +
            "WHERE id IN (" +
                    "SELECT e.id FROM #{#entityName} e " +
                    "JOIN e.availability a " +
                    "JOIN a.product p " +
                    "WHERE p.id = :productId" +
            ") " +
            "AND date >= :startDate " +
            "AND date <= :endDate"
    )
    void deleteAllByDateRange(@Param("productId") Long productId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    void deleteAllByAvailabilityProductIdAndDateGreaterThanEqual(Long productId, LocalDate date);
    void deleteAllByAvailabilityProductExternalSourceSource(BookingManagerSource source);
}
