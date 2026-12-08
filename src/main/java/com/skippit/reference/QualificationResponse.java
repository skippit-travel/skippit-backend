package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record QualificationResponse(Long id, String title, String country, QualificationType type) {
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
