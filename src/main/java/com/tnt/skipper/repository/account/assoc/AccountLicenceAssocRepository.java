package com.tnt.skipper.repository.account.assoc;

import com.tnt.skipper.model.account.assoc.AccountLicenceAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AccountLicenceAssocRepository extends CrudRepository<AccountLicenceAssoc, AccountLicenceAssoc.ID> {
	List<AccountLicenceAssoc> findAllByAccountId(Long accountId);
	void deleteAllByAccountId(Long accountId);
}
