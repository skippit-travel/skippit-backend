package com.skippit.repository.product.crew.assoc;

import com.skippit.model.product.crew.assoc.CrewReviewAssoc;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
public interface CrewReviewRepository extends CrudRepository<CrewReviewAssoc, CrewReviewAssoc.ID> {
	List<CrewReviewAssoc> findAllByCrewId(Long id);
}
