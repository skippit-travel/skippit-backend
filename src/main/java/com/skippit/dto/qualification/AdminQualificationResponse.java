package com.skippit.dto.qualification;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.qualification.Qualification;
import com.skippit.model.qualification.QualificationType;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminQualificationResponse(Long id, Status status, String title, String country, QualificationType type) {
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
