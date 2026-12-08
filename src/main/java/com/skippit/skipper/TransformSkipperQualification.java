package com.skippit.skipper;

import com.skippit.reference.TransformQualification;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.TransformFile;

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
