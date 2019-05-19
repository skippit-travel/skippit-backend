package com.tnt.skipper.repository.account.business;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public interface BusinessAccountRepository extends AbstractRepository<BusinessAccount> {

	@Modifying
	@Query("UPDATE #{#entityName} set status = :status WHERE id = :id")
	void updateStatus(@Param("id") Long id, @Param("status") Status status);
}
