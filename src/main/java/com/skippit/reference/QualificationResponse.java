package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record QualificationResponse(@NotNull Long id, @NotNull String title, String country, @NotNull QualificationType type) {
    public static QualificationResponse from(Qualification qualification) {
        if (qualification == null) return null;
        return new QualificationResponse(
                qualification.getId(),
                qualification.getTitle(),
                qualification.getCountry(),
                qualification.getType()
        );
    }
}
