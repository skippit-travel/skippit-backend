package com.tnt.skipper.repository.product.crew.assoc;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.crew.assoc.UserCrewAssoc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserCrewAssocRepository extends CrudRepository<UserCrewAssoc, UserCrewAssoc.ID> {
    List<UserCrewAssoc> findAllByUserId(Long userId);
    long countByUserIdAndCrewStatusNot(Long userId, Status status);
    Page<UserCrewAssoc> findAllByUserIdAndCrewStatusNot(Long id, Status status, Pageable pageable);
    Optional<UserCrewAssoc> findByUserIdAndCrewIdAndCrewStatusNot(Long userId, Long crewId, Status status);
	void deleteAllByCrewId(Long crewId);
}
