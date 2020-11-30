package com.tnt.skipper.repository.account.business.assoc;

import com.tnt.skipper.model.account.business.assoc.UserAccountAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserAccountAssocRepository extends AbstractRepository<UserAccountAssoc> {
	UserAccountAssoc findByUserId(Long id);
	UserAccountAssoc findByAccountId(Long id);
	List<UserAccountAssoc> findAllByAccountIdIn(List<Long> ids);
	UserAccountAssoc findByAccountIdAndAccountStatus(Long id, Status status);

	@Modifying
	@Query("UPDATE #{#entityName} set status = 'DELETED' WHERE account_fk = :accountId")
	void markDeleteByAccountId(@Param("accountId") Long accountId);
}
