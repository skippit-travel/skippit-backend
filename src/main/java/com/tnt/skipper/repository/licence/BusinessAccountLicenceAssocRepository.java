package com.tnt.skipper.repository.licence;

import com.tnt.skipper.model.Status;
import com.tnt.skipper.model.licence.BusinessAccountLicenceAssoc;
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
public interface BusinessAccountLicenceAssocRepository extends AbstractRepository<BusinessAccountLicenceAssoc> {

	@Modifying
	@Query("UPDATE #{#entityName} set status = 'DELETED' WHERE account_fk = :accountId")
	void markDeleteByAccountId(@Param("accountId") Long accountId);
}
