package com.tnt.skipper.repository.account.assoc;

import com.tnt.skipper.model.account.assoc.AccountAreaGroupAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AccountAreaGroupAssocRepository extends CrudRepository<AccountAreaGroupAssoc, AccountAreaGroupAssoc.ID> {
	List<AccountAreaGroupAssoc> findAllByAccountId(Long accountId);
	void deleteAllByAccountId(Long accountId);
}
