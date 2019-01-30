package com.tnt.skipper.repository.availability;

import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AvailabilityItemRepository extends AbstractRepository<AvailabilityItem> {
	void deleteByAvailabilityIdInAndIdNotIn(List<Long> availabilities, List<Long> ids);
}
