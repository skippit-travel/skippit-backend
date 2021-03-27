package com.tnt.skipper.transform;

import com.tnt.skipper.dto.licence.LicenceDto;
import com.tnt.skipper.model.licence.Licence;

/**
 * @author TnT
 */
public class TransformLicence {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformLicence() {}

	public static LicenceDto toDtoPublic(Licence ent) {
		return LicenceDto.builder()
				.id(ent.getId())
				.code(ent.getCode())
				.description(ent.getDescription())
				.build();
	}

	public static LicenceDto toDtoAdmin(Licence ent) {
		return LicenceDto.builder()
				.id(ent.getId())
				.status(ent.getStatus())
				.code(ent.getCode())
				.description(ent.getDescription())
				.build();
	}

	public static Licence fromDtoAdmin(LicenceDto dto) {
		Licence ent = new Licence();
		ent.setId(dto.getId());
		ent.setStatus(dto.getStatus());
		ent.setCode(dto.getCode());
		ent.setDescription(dto.getDescription());
		return ent;
	}
}
