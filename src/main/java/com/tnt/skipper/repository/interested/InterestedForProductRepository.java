package com.tnt.skipper.repository.interested;

import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.interested.InterestedForProduct;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author TnT
 */
@Repository
public interface InterestedForProductRepository extends AbstractRepository<InterestedForProduct> {
	InterestedForProduct findOneByEmail(String email);

	// TODO: for these queries to work we'll have to somehow escape the ?, which is not possible
	// A possible solution is to create another duplicate to ? operator in postgres
//	@Query(value = "SELECT * FROM skp_interested_for_product WHERE (account_types)::jsonb ? :type", nativeQuery = true)
//	List<InterestedForProduct> findAllByAccountType(@Param("type") AccountType type);
//
//	@Query(value = "SELECT * FROM skp_interested_for_product WHERE account_types ?| :types", nativeQuery = true)
//	List<InterestedForProduct> findAllByAccountTypes(@Param("types") List<AccountType> types);
}
