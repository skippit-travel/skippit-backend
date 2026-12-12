package com.skippit.availability;

import com.skippit.provider.ProviderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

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
    @Modifying
    @Query(
        "DELETE FROM #{#entityName} d " +
        "WHERE d.availability.id IN (" +
        "SELECT a.id FROM Availability a JOIN Yacht y ON y.id = a.product.id WHERE y.bookingConnection.provider = :provider" +
        ")"
    )
    void deleteAllBookedThrough(@Param("provider") ProviderType provider);
}
