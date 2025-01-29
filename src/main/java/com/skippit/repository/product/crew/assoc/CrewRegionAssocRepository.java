package com.skippit.repository.product.crew.assoc;

import com.skippit.model.product.crew.assoc.CrewRegionAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CrewRegionAssocRepository extends CrudRepository<CrewRegionAssoc, CrewRegionAssoc.ID> {
	List<CrewRegionAssoc> findAllByCrewId(Long crewId);
	void deleteAllByCrewId(Long crewId);
}
