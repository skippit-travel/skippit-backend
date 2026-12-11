package com.skippit.email;

import java.util.Locale;

public class TransformEmailTranslation {
    private TransformEmailTranslation() {}

    public static EmailTranslation fromDto(Long id, Locale locale, EmailTranslationDto dto) {
        EmailTranslation entity = new EmailTranslation();
        entity.setId(id);
        entity.setStatus(dto.status());
        entity.setLocale(locale);
        entity.setSubject(dto.subject());
        entity.setBody(dto.body());
        return entity;
    }
}
