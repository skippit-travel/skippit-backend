package com.tnt.skipper.repository.product.crew.assoc;

import com.tnt.skipper.model.product.crew.assoc.UserCrewAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserCrewAssocRepository extends CrudRepository<UserCrewAssoc, UserCrewAssoc.ID> {
	UserCrewAssoc findByUserId(Long id);
	UserCrewAssoc findByCrewId(Long id);
	void deleteAllByCrewId(Long crewId);
}
