package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminQualificationResponse(@NotNull Long id, @NotNull Status status, @NotNull String title, String country, @NotNull QualificationType type) {
    public static AdminQualificationResponse from(Qualification qualification) {
        return new AdminQualificationResponse(
                qualification.getId(),
                qualification.getStatus(),
                qualification.getTitle(),
                qualification.getCountry(),
                qualification.getType()
        );
    }
}
