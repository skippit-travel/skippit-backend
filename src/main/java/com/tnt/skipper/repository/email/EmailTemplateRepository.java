package com.tnt.skipper.repository.email;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

/**
 * @author TnT
 */
@Repository
public interface EmailTemplateRepository extends AbstractRepository<EmailTemplate> {
	EmailTemplate findOneByStatusAndEvent(Status status, EmailEvent event);
}
