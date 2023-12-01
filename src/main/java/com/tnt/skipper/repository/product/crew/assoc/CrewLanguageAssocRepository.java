package com.tnt.skipper.repository.product.crew.assoc;

import com.tnt.skipper.model.product.crew.assoc.CrewLanguageAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CrewLanguageAssocRepository extends CrudRepository<CrewLanguageAssoc, CrewLanguageAssoc.ID> {
	List<CrewLanguageAssoc> findAllByCrewId(Long crewId);
	void deleteAllByCrewId(Long crewId);
}
