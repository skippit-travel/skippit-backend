package com.skippit.transform;

import com.skippit.dto.language.LanguageDto;
import com.skippit.model.base.Status;
import com.skippit.model.language.Language;

public class TransformLanguage {
    private TransformLanguage() {}

    public static Language get(Long id, String code, String description, String iso) {
        Language language = new Language();
        language.setStatus(Status.ACTIVE);
        language.setId(id);
        language.setCode(code);
        language.setDescription(description);
        language.setIso(iso);
        return language;
    }

    public static LanguageDto toDtoPublic(Language entity) {
        return LanguageDto.builder()
                .id(entity.getId())
                .iso(entity.getIso())
                .code(entity.getCode())
                .description(entity.getDescription())
                .build();
    }

    public static Language fromDtoAdmin(LanguageDto dto) {
        Language ent = new Language();
        ent.setId(dto.getId());
        ent.setStatus(dto.getStatus());
        ent.setIso(dto.getIso());
        ent.setCode(dto.getCode());
        ent.setDescription(dto.getDescription());
        return ent;
    }

    public static LanguageDto toDtoAdmin(Language entity) {
        return LanguageDto.builder()
                .id(entity.getId())
                .status(entity.getStatus())
                .iso(entity.getIso())
                .code(entity.getCode())
                .description(entity.getDescription())
                .build();
    }
}
