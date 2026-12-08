package com.skippit.email;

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
