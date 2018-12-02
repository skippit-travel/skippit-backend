package com.tnt.skipper.repository.account.business;

import com.tnt.skipper.model.Status;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface BusinessAccountRepository extends AbstractRepository<BusinessAccount> {
	public List<BusinessAccount> findAllByStatus(@Param("status") Status status);
}
