package com.tnt.skipper.transform;

import com.tnt.skipper.dto.qualification.QualificationDto;
import com.tnt.skipper.model.qualification.Qualification;

/**
 *
 * @author TnT
 *
 */
public class TransformQualification {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformQualification() {}

	/**
	 * Transform Qualification to QualificationDto
	 *
	 * @param ent Qualification to be transformed
	 * @return Transformed QualificationDto
	 */
	public static QualificationDto toDto(Qualification ent) {
		if ( ent == null ) return null;
		return QualificationDto.builder()
				.id(ent.getId())
				.licenceType(ent.getLicenceType())
				.licence(ent.getLicence())
				.other(ent.getOther())
				.build();
	}

	/**
	 * Transform QualificationDto to Qualification
	 *
	 * @param dto QualificationDto to be transformed
	 * @return Transformed Qualification
	 */
	public static Qualification fromDto(QualificationDto dto) {
		if ( dto == null ) return null;
		Qualification ent = new Qualification();
		ent.setId(dto.getId());
		ent.setLicenceType(dto.getLicenceType());
		ent.setLicence(dto.getLicence());
		ent.setOther(dto.getOther());
		return ent;
	}
}
