package com.tnt.skipper.transform.product.crew;

import com.tnt.skipper.dto.product.crew.CrewQualificationDto;
import com.tnt.skipper.model.product.crew.assoc.CrewQualificationAssoc;
import com.tnt.skipper.transform.TransformFile;

/**
 * @author TnT
 */
public class TransformCrewQualification {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformCrewQualification() {}

	/**
	 * Transform Qualification to QualificationDto
	 *
	 * @param ent Qualification to be transformed
	 * @return Transformed QualificationDto
	 */
	public static CrewQualificationDto toDto(CrewQualificationAssoc ent) {
		if ( ent == null ) return null;
		return CrewQualificationDto.builder()
				.id(ent.getId())
				.qualification(TransformQualification.toDtoPublic(ent.getQualification()))
				.other(ent.getOther())
                .photo(ent.getPhoto() != null ? TransformFile.toDto(ent.getPhoto()) : null)
				.build();
	}

	/**
	 * Transform QualificationDto to Qualification
	 *
	 * @param dto QualificationDto to be transformed
	 * @return Transformed Qualification
	 */
	public static CrewQualificationAssoc fromDto(CrewQualificationDto dto) {
		if ( dto == null ) return null;
		CrewQualificationAssoc ent = new CrewQualificationAssoc();
		ent.setId(dto.getId());
		ent.setQualification(TransformQualification.fromDtoAdmin(dto.getQualification()));
		ent.setOther(dto.getOther());
		return ent;
	}
}
