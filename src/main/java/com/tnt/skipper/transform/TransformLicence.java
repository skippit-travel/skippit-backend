package com.tnt.skipper.transform;

import com.tnt.skipper.dto.licence.LicenceDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.licence.Licence;

/**
 * @author TnT
 */
public class TransformLicence {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformLicence() {}

	public static Licence get(Long id, String title, String country) {
		Licence ent = new Licence();
		ent.setStatus(Status.ACTIVE);
		ent.setId(id);
		ent.setTitle(title);
		ent.setCountry(country);
		return ent;
	}

	public static LicenceDto toDtoPublic(Licence ent) {
		return LicenceDto.builder()
				.id(ent.getId())
				.title(ent.getTitle())
				.country(ent.getCountry())
				.build();
	}

	public static LicenceDto toDtoAdmin(Licence ent) {
		return LicenceDto.builder()
				.id(ent.getId())
				.status(ent.getStatus())
				.title(ent.getTitle())
				.country(ent.getCountry())
				.build();
	}

	public static Licence fromDtoAdmin(LicenceDto dto) {
		Licence ent = new Licence();
		ent.setId(dto.getId());
		ent.setStatus(dto.getStatus());
		ent.setTitle(dto.getTitle());
		ent.setCountry(dto.getCountry());
		return ent;
	}
}
