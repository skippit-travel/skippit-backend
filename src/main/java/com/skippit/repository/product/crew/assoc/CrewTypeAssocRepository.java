package com.skippit.repository.product.crew.assoc;

import com.skippit.model.product.crew.assoc.CrewTypeAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CrewTypeAssocRepository extends CrudRepository<CrewTypeAssoc, CrewTypeAssoc.ID> {
	List<CrewTypeAssoc> findAllByCrewId(Long crewId);
	void deleteAllByCrewId(Long crewId);
}
