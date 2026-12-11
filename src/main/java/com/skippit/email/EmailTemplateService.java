package com.skippit.email;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmailTemplateService extends AbstractService<EmailTemplate, EmailTemplateRepository> {
    public EmailTemplateService(EmailTemplateRepository repo) {
        super(repo);
    }

    public Optional<EmailTemplate> findWithTranslations(Long id) {
        return repo.findWithTranslationsById(id);
    }

    public EmailTemplate update(Long id, EmailTemplateDto dto) {
        Map<Locale, Long> translationIds = findWithTranslations(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))
                .getTranslations()
                .stream()
                .collect(Collectors.toMap(EmailTranslation::getLocale, EmailTranslation::getId, (first, second) -> first));
        return repo.save(TransformEmailTemplate.fromDto(id, dto, translationIds));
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
