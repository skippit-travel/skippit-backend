package com.skippit.email;

import com.skippit.common.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;
import java.util.Map;

public record EmailTemplateDto(
        Status status,
        @NotNull(message = "email.template.event.null") EmailEvent event,
        @Valid EmailTemplateTestDto test,
        @Valid @HasDefaultLocale Map<Locale, EmailTranslationDto> translations
) {
}
