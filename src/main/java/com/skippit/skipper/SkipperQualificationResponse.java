package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.reference.QualificationResponse;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperQualificationResponse(@NotNull Long id, @NotNull QualificationResponse qualification, String other, @NotNull ImageResponse photo) {
    public static SkipperQualificationResponse from(SkipperQualificationAssoc assoc, MediaUrls mediaUrls) {
        return new SkipperQualificationResponse(
                assoc.getId(),
                QualificationResponse.from(assoc.getQualification()),
                assoc.getOther(),
                ImageResponse.from(assoc.getPhoto(), mediaUrls)
        );
    }
}
