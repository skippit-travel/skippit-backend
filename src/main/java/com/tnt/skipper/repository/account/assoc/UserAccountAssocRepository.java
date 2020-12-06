package com.tnt.skipper.repository.account.assoc;

import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserAccountAssocRepository extends CrudRepository<UserAccountAssoc, UserAccountAssoc.ID> {
	UserAccountAssoc findByUserId(Long id);
	UserAccountAssoc findByAccountId(Long id);
	void deleteAllByAccountId(Long accountId);
}
