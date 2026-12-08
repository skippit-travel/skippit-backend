package com.skippit.service.email;

import com.skippit.model.base.Status;
import com.skippit.model.email.EmailEvent;
import com.skippit.model.email.EmailTemplate;
import com.skippit.repository.email.EmailTemplateRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class EmailTemplateService extends AbstractService<EmailTemplate, EmailTemplateRepository> {
    public EmailTemplateService(EmailTemplateRepository repo) {
        super(repo);
    }

    public EmailTemplate findOneByEvent(EmailEvent event) {
        return getRepo().findOneByStatusAndEvent(Status.ACTIVE, event);
    }
}
