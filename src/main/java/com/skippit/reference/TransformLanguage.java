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

    public static Language get(Long id) {
        Language language = new Language();
        language.setId(id);
        return language;
    }

    public static Language fromDtoAdmin(Long id, LanguageDto dto) {
        Language ent = new Language();
        ent.setId(id);
        ent.setStatus(dto.status());
        ent.setIso(dto.iso());
        ent.setCode(dto.code());
        ent.setDescription(dto.description());
        return ent;
    }
}
