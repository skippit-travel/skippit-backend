package com.skippit.transform.product.crew;

import com.skippit.dto.qualification.QualificationDto;
import com.skippit.model.base.Status;
import com.skippit.model.qualification.Qualification;
import com.skippit.model.qualification.QualificationType;

public class TransformQualification {
    private TransformQualification() {}

    public static Qualification get(Long id) {
        if (id == null) return null;
        Qualification ent = new Qualification();
        ent.setId(id);
        return ent;
    }

    public static Qualification get(Long id, String title, String country, QualificationType type) {
        Qualification ent = new Qualification();
        ent.setStatus(Status.ACTIVE);
        ent.setId(id);
        ent.setTitle(title);
        ent.setCountry(country);
        ent.setType(type);
        return ent;
    }

    public static QualificationDto toDtoPublic(Qualification ent) {
        if (ent == null) return null;
        return QualificationDto.builder()
                .id(ent.getId())
                .title(ent.getTitle())
                .country(ent.getCountry())
                .type(ent.getType())
                .build();
    }

    public static QualificationDto toDtoAdmin(Qualification ent) {
        if (ent == null) return null;
        return QualificationDto.builder()
                .id(ent.getId())
                .status(ent.getStatus())
                .title(ent.getTitle())
                .country(ent.getCountry())
                .type(ent.getType())
                .build();
    }

    public static Qualification fromDtoAdmin(QualificationDto dto) {
        if (dto == null) return null;
        Qualification ent = new Qualification();
        ent.setId(dto.getId());
        ent.setStatus(dto.getStatus());
        ent.setTitle(dto.getTitle());
        ent.setCountry(dto.getCountry());
        ent.setType(dto.getType());
        return ent;
    }
}
