package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.dto.qualification.QualificationResponse;
import com.skippit.model.product.crew.assoc.CrewQualificationAssoc;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CrewQualificationResponse(Long id, QualificationResponse qualification, String other, ImageResponse photo) {
    public static CrewQualificationResponse from(CrewQualificationAssoc assoc, MediaUrls mediaUrls) {
        return new CrewQualificationResponse(
                assoc.getId(),
                QualificationResponse.from(assoc.getQualification()),
                assoc.getOther(),
                ImageResponse.from(assoc.getPhoto(), mediaUrls)
        );
    }
}
