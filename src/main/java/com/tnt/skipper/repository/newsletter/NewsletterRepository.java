package com.tnt.skipper.repository.newsletter;

import com.tnt.skipper.model.newsletter.Newsletter;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author TnT
 */
@Repository
public interface NewsletterRepository extends AbstractRepository<Newsletter> {
	Newsletter findOneByEmail(String email);
	Optional<Newsletter> findOneByUnsubscribeToken(String token);
	void deleteByUnsubscribeToken(String token);

	// TODO: for these queries to work we'll have to somehow escape the ?, which is not possible
	// A possible solution is to create another duplicate to ? operator in postgres
//	@Query(value = "SELECT * FROM skp_newsletter WHERE (account_types)::jsonb ? :type", nativeQuery = true)
//	List<Newsletter> findAllByAccountType(@Param("type") AccountType type);
//
//	@Query(value = "SELECT * FROM skp_newsletter WHERE account_types ?| :types", nativeQuery = true)
//	List<Newsletter> findAllByAccountTypes(@Param("types") List<AccountType> types);
}
