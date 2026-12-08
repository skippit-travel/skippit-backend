package com.skippit.repository.newsletter;

import com.skippit.model.newsletter.Newsletter;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NewsletterRepository extends AbstractRepository<Newsletter> {
    Newsletter findOneByEmail(String email);
    Optional<Newsletter> findOneByUnsubscribeToken(String token);
    void deleteByUnsubscribeToken(String token);
}
