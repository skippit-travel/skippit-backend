package com.skippit.repository.product.crew.assoc;

import com.skippit.model.product.crew.assoc.CrewAreaGroupAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CrewAreaGroupAssocRepository extends CrudRepository<CrewAreaGroupAssoc, CrewAreaGroupAssoc.ID> {
	List<CrewAreaGroupAssoc> findAllByCrewId(Long crewId);
	void deleteAllByCrewId(Long crewId);
}
