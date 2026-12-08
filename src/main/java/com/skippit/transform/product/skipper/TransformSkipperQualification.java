package com.skippit.transform.product.skipper;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.skipper.SkipperQualificationDto;
import com.skippit.model.product.skipper.assoc.SkipperQualificationAssoc;
import com.skippit.transform.TransformFile;

public class TransformSkipperQualification {
    private TransformSkipperQualification() {}

    public static SkipperQualificationDto toDto(SkipperQualificationAssoc ent, MediaUrls mediaUrls) {
        if ( ent == null ) return null;
        return SkipperQualificationDto.builder()
                .id(ent.getId())
                .qualification(TransformQualification.toDtoPublic(ent.getQualification()))
                .other(ent.getOther())
                .photo(ent.getPhoto() != null ? TransformFile.toImage(ent.getPhoto(), mediaUrls) : null)
                .build();
    }
}
