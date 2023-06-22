package com.tnt.skipper.repository.availability;

import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.repository.AbstractRepository;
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
public interface AvailabilityPeriodRepository extends AbstractRepository<AvailabilityPeriod> {

	@Modifying
	@Query(value = "DELETE FROM #{#entityName} WHERE id IN :ids")
	void deleteAllByIdIn(@Param("ids") List<Long> ids);
}
