package com.tnt.skipper.transform;

import com.tnt.skipper.dto.language.LanguageDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;

/**
 * @author TnT
 */
public class TransformLanguage {

	/**
	 * Private constructor to hide the public implicit one
	 */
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
//				.insertedAt(entity.getInsertedAt())
				.iso(entity.getIso())
				.code(entity.getCode())
				.description(entity.getDescription())
				.build();
	}
}
