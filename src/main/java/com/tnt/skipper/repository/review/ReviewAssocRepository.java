package com.tnt.skipper.repository.review;

import com.tnt.skipper.model.review.ReviewAssoc;
import com.tnt.skipper.repository.AbstractRepository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
public interface ReviewAssocRepository extends AbstractRepository<ReviewAssoc> {
	List<ReviewAssoc> findAllByAccountId(Long id);
}
