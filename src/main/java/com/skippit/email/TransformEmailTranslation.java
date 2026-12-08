package com.skippit.email;

import java.util.Locale;

public class TransformEmailTranslation {
    private TransformEmailTranslation() {}

    public static EmailTranslation fromDto(Locale locale, EmailTranslationDto dto) {
        EmailTranslation entity = new EmailTranslation();
        entity.setId(dto.getId());
        entity.setStatus(dto.getStatus());
        entity.setLocale(locale);
        entity.setSubject(dto.getSubject());
        entity.setBody(dto.getBody());
        return entity;
    }
}
