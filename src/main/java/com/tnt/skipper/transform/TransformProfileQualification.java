package com.tnt.skipper.transform;

import com.tnt.skipper.dto.business.profile.ProfileQualificationDto;
import com.tnt.skipper.model.account.assoc.AccountQualificationAssoc;

/**
 * @author TnT
 */
public class TransformProfileQualification {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformProfileQualification() {}

	/**
	 * Transform Qualification to QualificationDto
	 *
	 * @param ent Qualification to be transformed
	 * @return Transformed QualificationDto
	 */
	public static ProfileQualificationDto toDto(AccountQualificationAssoc ent) {
		if ( ent == null ) return null;
		return ProfileQualificationDto.builder()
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
	public static AccountQualificationAssoc fromDto(ProfileQualificationDto dto) {
		if ( dto == null ) return null;
		AccountQualificationAssoc ent = new AccountQualificationAssoc();
		ent.setId(dto.getId());
		ent.setQualification(TransformQualification.fromDtoAdmin(dto.getQualification()));
		ent.setOther(dto.getOther());
		return ent;
	}
}
