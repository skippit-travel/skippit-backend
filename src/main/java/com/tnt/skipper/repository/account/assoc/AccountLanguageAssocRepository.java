package com.tnt.skipper.repository.account.assoc;

import com.tnt.skipper.model.account.assoc.AccountLanguageAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AccountLanguageAssocRepository extends CrudRepository<AccountLanguageAssoc, AccountLanguageAssoc.ID> {
	List<AccountLanguageAssoc> findAllByAccountId(Long accountId);
	void deleteAllByAccountId(Long accountId);
}
