package com.skippit.service.email;

import com.skippit.model.base.Status;
import com.skippit.model.email.EmailEvent;
import com.skippit.model.email.EmailTemplate;
import com.skippit.model.email.EmailTemplateTest;
import com.skippit.repository.email.EmailTemplateRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmailTemplateService extends AbstractService<EmailTemplate, EmailTemplateRepository> {
    public EmailTemplateService(EmailTemplateRepository repo) {
        super(repo);
    }

    public Optional<EmailTemplate> findWithTranslations(Long id) {
        return repo.findWithTranslationsById(id);
    }

    public Optional<EmailTemplate> updateTest(Long id, EmailTemplateTest test) {
        return repo.findById(id).map(template -> {
            template.setTest(test);
            return repo.save(template);
        });
    }

    public EmailTemplate findOneByEvent(EmailEvent event) {
        return repo.findOneByStatusAndEvent(Status.ACTIVE, event);
    }
}
