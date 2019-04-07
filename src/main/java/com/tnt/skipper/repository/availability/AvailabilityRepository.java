package com.tnt.skipper.repository.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AvailabilityRepository extends AbstractRepository<Availability> {
	void deleteByAvailabilityConfigIdAndIdNotIn(Long availabilityConfigId, List<Long> ids);
}
