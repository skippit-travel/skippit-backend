package com.skippit.transform.product.crew;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.crew.CrewQualificationDto;
import com.skippit.model.product.crew.assoc.CrewQualificationAssoc;
import com.skippit.transform.TransformFile;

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
	public static CrewQualificationDto toDto(CrewQualificationAssoc ent, MediaUrls mediaUrls) {
		if ( ent == null ) return null;
		return CrewQualificationDto.builder()
				.id(ent.getId())
				.qualification(TransformQualification.toDtoPublic(ent.getQualification()))
				.other(ent.getOther())
                .photo(ent.getPhoto() != null ? TransformFile.toImage(ent.getPhoto(), mediaUrls) : null)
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
