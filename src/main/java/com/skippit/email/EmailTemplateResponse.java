package com.skippit.email;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmailTemplateResponse(
        Long id,
        Status status,
        EmailEvent event,
        EmailTemplateTestResponse test,
        Map<Locale, EmailTranslationResponse> translations
) {
    public static EmailTemplateResponse from(EmailTemplate template) {
        Map<Locale, EmailTranslationResponse> translations = new HashMap<>();
        template.getTranslations()
                .forEach(translation -> translations.put(translation.getLocale(), EmailTranslationResponse.from(translation)));

        return new EmailTemplateResponse(
                template.getId(),
                template.getStatus(),
                template.getEvent(),
                EmailTemplateTestResponse.from(template.getTest()),
                translations
        );
    }
}
