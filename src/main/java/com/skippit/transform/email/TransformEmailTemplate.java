package com.skippit.transform.email;

import com.skippit.dto.email.EmailTemplateDto;
import com.skippit.model.email.EmailTemplate;
import com.skippit.model.email.EmailTranslation;

import java.util.*;

public class TransformEmailTemplate {
    private TransformEmailTemplate() {}

    public static EmailTemplate fromDto(EmailTemplateDto dto) {
        Set<EmailTranslation> translations = new HashSet<>();
        dto.getTranslations()
                .forEach((locale, translation) -> translations.add(TransformEmailTranslation.fromDto(locale, translation)));

        EmailTemplate entity = new EmailTemplate();
        entity.setId(dto.getId());
        entity.setStatus(dto.getStatus());
        entity.setEvent(dto.getEvent());
        entity.setTranslations(translations);
        entity.setTest(TransformEmailTemplateTest.fromDto(dto.getTest()));

        return entity;
    }
}
