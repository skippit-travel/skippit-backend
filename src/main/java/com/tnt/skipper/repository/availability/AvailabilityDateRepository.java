package com.tnt.skipper.repository.availability;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.repository.AbstractGenericRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
    @Query(value = "DELETE FROM #{#entityName} WHERE availabilityPeriod.id IN :periodIds")
    void deleteAllByAvailabilityPeriodIdIn(@Param("periodIds") List<Long> periodIds);
}