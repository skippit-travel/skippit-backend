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
//	@Query(value = "SELECT * FROM skp_newsletter WHERE (crew_types)::jsonb ? :type", nativeQuery = true)
//	List<Newsletter> findAllByCrewType(@Param("type") CrewType type);
//
//	@Query(value = "SELECT * FROM skp_newsletter WHERE crew_types ?| :types", nativeQuery = true)
//	List<Newsletter> findAllByCrewTypes(@Param("types") List<CrewType> types);
}
