package com.tnt.skipper.repository.availability;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.repository.AbstractGenericRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AvailabilityDateRepository extends AbstractGenericRepository<AvailabilityDate> {
    @Modifying
    @Query(value = "DELETE FROM #{#entityName} WHERE id IN :ids")
    void deleteAllByIdIn(@Param("ids") List<Long> ids);

    @Modifying
    @Query(value = "DELETE FROM #{#entityName} WHERE date >= :startDate AND date <= :endDate")
    void deleteAllByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    void deleteAllByAvailabilityCrewId(Long id);
}