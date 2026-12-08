package com.skippit.dto.language;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.language.Language;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LanguageResponse(Long id, String iso, String code, String description) {
    public static LanguageResponse from(Language language) {
        return new LanguageResponse(language.getId(), language.getIso(), language.getCode(), language.getDescription());
    }
}
