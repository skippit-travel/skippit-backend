package com.skippit.email;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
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

    public Optional<EmailTemplateResponse> updateTest(Long id, EmailTemplateTest test) {
        return repo.findById(id).map(template -> {
            template.setTest(test);
            return EmailTemplateResponse.from(repo.save(template));
        });
    }

    public EmailTemplate findOneByEvent(EmailEvent event) {
        return repo.findOneByStatusAndEvent(Status.ACTIVE, event);
    }
}
