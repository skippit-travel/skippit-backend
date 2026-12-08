package com.skippit.newsletter;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NewsletterRepository extends AbstractRepository<Newsletter> {
    Newsletter findOneByEmail(String email);
    Optional<Newsletter> findOneByUnsubscribeToken(String token);
    void deleteByUnsubscribeToken(String token);
}
