package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LanguageResponse(@NotNull Long id, String iso, @NotNull String code, String description) {
    public static LanguageResponse from(Language language) {
        return new LanguageResponse(language.getId(), language.getIso(), language.getCode(), language.getDescription());
    }
}
