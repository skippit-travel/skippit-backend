package com.skippit.newsletter;

import com.skippit.common.AbstractRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Repository
public interface NewsletterRepository extends AbstractRepository<Newsletter> {
    Newsletter findOneByEmail(String email);
    Optional<Newsletter> findOneByUnsubscribeToken(String token);
    void deleteByUnsubscribeToken(String token);

    @Modifying
    @Query("UPDATE Newsletter n SET n.confirmationSentAt = :now WHERE n.id = :id AND (n.confirmationSentAt IS NULL OR n.confirmationSentAt < :resendBefore)")
    int markConfirmationSent(@Param("id") Long id, @Param("now") LocalDateTime now, @Param("resendBefore") LocalDateTime resendBefore);

    @Modifying
    @Query("UPDATE Newsletter n SET n.locale = :locale WHERE n.id = :id")
    void updateLocale(@Param("id") Long id, @Param("locale") Locale locale);

    @Modifying
    @Query("UPDATE Newsletter n SET n.confirmedAt = :now WHERE n.id = :id AND n.confirmedAt IS NULL")
    int markConfirmed(@Param("id") Long id, @Param("now") LocalDateTime now);
}
