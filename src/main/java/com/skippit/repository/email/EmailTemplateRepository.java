package com.skippit.repository.email;

import com.skippit.model.base.Status;
import com.skippit.model.email.EmailEvent;
import com.skippit.model.email.EmailTemplate;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

/**
 * @author TnT
 */
@Repository
public interface EmailTemplateRepository extends AbstractRepository<EmailTemplate> {
	EmailTemplate findOneByStatusAndEvent(Status status, EmailEvent event);
}
