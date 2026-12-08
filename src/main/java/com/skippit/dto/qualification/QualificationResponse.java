package com.skippit.dto.qualification;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.qualification.Qualification;
import com.skippit.model.qualification.QualificationType;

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
