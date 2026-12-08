package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.dto.qualification.QualificationResponse;
import com.skippit.model.product.skipper.assoc.SkipperQualificationAssoc;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperQualificationResponse(Long id, QualificationResponse qualification, String other, ImageResponse photo) {
    public static SkipperQualificationResponse from(SkipperQualificationAssoc assoc, MediaUrls mediaUrls) {
        return new SkipperQualificationResponse(
                assoc.getId(),
                QualificationResponse.from(assoc.getQualification()),
                assoc.getOther(),
                ImageResponse.from(assoc.getPhoto(), mediaUrls)
        );
    }
}
