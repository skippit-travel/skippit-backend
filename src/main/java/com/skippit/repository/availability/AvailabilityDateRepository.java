package com.skippit.repository.availability;

import com.skippit.model.availability.AvailabilityDate;
import com.skippit.repository.AbstractGenericRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AvailabilityDateRepository extends AbstractGenericRepository<AvailabilityDate> {

    @Modifying
    @Query(value =
            "DELETE FROM #{#entityName} " +
            "WHERE id IN (" +
                    "SELECT e.id FROM #{#entityName} e " +
                    "JOIN e.availability a " +
                    "JOIN a.crew c " +
                    "WHERE c.id = :crewId" +
            ") " +
            "AND date >= :startDate " +
            "AND date <= :endDate"
    )
    void deleteAllByDateRange(@Param("crewId") Long crewId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    void deleteAllByAvailabilityCrewIdAndDateGreaterThanEqual(Long id, LocalDate date);
}