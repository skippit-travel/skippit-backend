package com.skippit.reference;

import com.skippit.common.Status;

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

    public static Language fromDtoAdmin(LanguageDto dto) {
        Language ent = new Language();
        ent.setId(dto.getId());
        ent.setStatus(dto.getStatus());
        ent.setIso(dto.getIso());
        ent.setCode(dto.getCode());
        ent.setDescription(dto.getDescription());
        return ent;
    }
}
