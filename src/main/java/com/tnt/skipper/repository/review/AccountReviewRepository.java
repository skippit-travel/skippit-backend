package com.tnt.skipper.repository.review;

import com.tnt.skipper.model.review.AccountReviewAssoc;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
public interface AccountReviewRepository extends CrudRepository<AccountReviewAssoc, AccountReviewAssoc.ID> {
	List<AccountReviewAssoc> findAllByAccountId(Long id);
}
