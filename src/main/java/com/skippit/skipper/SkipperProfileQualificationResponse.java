package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.reference.QualificationResponse;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperProfileQualificationResponse(Long id, QualificationResponse qualification, String other) {
    public static SkipperProfileQualificationResponse from(SkipperQualificationAssoc assoc) {
        return new SkipperProfileQualificationResponse(
                assoc.getId(),
                QualificationResponse.from(assoc.getQualification()),
                assoc.getOther()
        );
    }
}
