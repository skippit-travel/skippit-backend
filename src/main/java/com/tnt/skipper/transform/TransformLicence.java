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

	public static LicenceDto toDto(Licence ent) {
		return LicenceDto.builder()
				.id(ent.getId())
				.code(ent.getCode())
				.description(ent.getDescr())
				.status(ent.getStatus())
				.build();
	}

	public static Licence fromDto(LicenceDto dto) {
		Licence ent = new Licence();
		ent.setId(dto.getId());
		ent.setCode(dto.getCode());
		ent.setDescr(dto.getDescription());
		ent.setStatus(dto.getStatus());
		return ent;
	}
}
