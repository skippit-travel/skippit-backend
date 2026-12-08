package com.skippit.transform.product.crew;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.crew.CrewQualificationDto;
import com.skippit.model.product.crew.assoc.CrewQualificationAssoc;
import com.skippit.transform.TransformFile;

public class TransformCrewQualification {
    private TransformCrewQualification() {}

    public static CrewQualificationDto toDto(CrewQualificationAssoc ent, MediaUrls mediaUrls) {
        if ( ent == null ) return null;
        return CrewQualificationDto.builder()
                .id(ent.getId())
                .qualification(TransformQualification.toDtoPublic(ent.getQualification()))
                .other(ent.getOther())
                .photo(ent.getPhoto() != null ? TransformFile.toImage(ent.getPhoto(), mediaUrls) : null)
                .build();
    }
}
