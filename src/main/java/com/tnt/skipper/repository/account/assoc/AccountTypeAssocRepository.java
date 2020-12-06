package com.tnt.skipper.repository.account.assoc;

import com.tnt.skipper.model.account.assoc.AccountTypeAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AccountTypeAssocRepository extends CrudRepository<AccountTypeAssoc, AccountTypeAssoc.ID> {
	List<AccountTypeAssoc> findAllByAccountId(Long accountId);
	void deleteAllByAccountId(Long accountId);
}
