package com.skippit.reference;

import com.skippit.common.Status;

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

    public static Qualification fromDtoAdmin(Long id, AdminQualificationDto dto) {
        Qualification ent = new Qualification();
        ent.setId(id);
        ent.setStatus(dto.status());
        ent.setTitle(dto.title());
        ent.setCountry(dto.country());
        ent.setType(dto.type());
        return ent;
    }
}
