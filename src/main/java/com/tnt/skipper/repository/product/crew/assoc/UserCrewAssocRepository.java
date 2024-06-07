package com.tnt.skipper.repository.product.crew.assoc;

import com.tnt.skipper.model.product.crew.assoc.UserCrewAssoc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserCrewAssocRepository extends CrudRepository<UserCrewAssoc, UserCrewAssoc.ID> {
	UserCrewAssoc findByUserId(Long id);
    Page<UserCrewAssoc> findAllByUserId(Long id, Pageable pageable);
	UserCrewAssoc findByCrewId(Long id);
    Optional<UserCrewAssoc> findByUserIdAndCrewId(Long userId, Long crewId);
	void deleteAllByCrewId(Long crewId);
}
