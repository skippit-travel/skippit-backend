package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminLanguageResponse(Long id, Status status, String iso, String code, String description) {
    public static AdminLanguageResponse from(Language language) {
        return new AdminLanguageResponse(
                language.getId(),
                language.getStatus(),
                language.getIso(),
                language.getCode(),
                language.getDescription()
        );
    }
}
