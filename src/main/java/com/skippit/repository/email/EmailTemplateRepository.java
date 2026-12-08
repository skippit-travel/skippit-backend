package com.skippit.repository.email;

import com.skippit.model.base.Status;
import com.skippit.model.email.EmailEvent;
import com.skippit.model.email.EmailTemplate;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailTemplateRepository extends AbstractRepository<EmailTemplate> {
    @EntityGraph(attributePaths = "translations")
    EmailTemplate findOneByStatusAndEvent(Status status, EmailEvent event);

    @EntityGraph(attributePaths = "translations")
    Optional<EmailTemplate> findWithTranslationsById(Long id);

    @Override
    @EntityGraph(attributePaths = "translations")
    List<EmailTemplate> findAllByStatus(Status status);
}
