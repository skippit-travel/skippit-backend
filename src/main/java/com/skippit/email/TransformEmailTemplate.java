package com.skippit.email;

import java.util.*;

public class TransformEmailTemplate {
    private TransformEmailTemplate() {}

    public static EmailTemplate fromDto(Long id, EmailTemplateDto dto, Map<Locale, Long> translationIds) {
        Set<EmailTranslation> translations = new HashSet<>();
        dto.translations()
                .forEach((locale, translation) -> translations.add(TransformEmailTranslation.fromDto(translationIds.get(locale), locale, translation)));

        EmailTemplate entity = new EmailTemplate();
        entity.setId(id);
        entity.setStatus(dto.status());
        entity.setEvent(dto.event());
        entity.setTranslations(translations);
        entity.setTest(TransformEmailTemplateTest.fromDto(dto.test()));

        return entity;
    }
}
