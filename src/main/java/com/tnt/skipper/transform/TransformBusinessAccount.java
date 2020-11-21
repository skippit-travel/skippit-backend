package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountTypeAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformBusinessAccount {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformBusinessAccount() {}

	/**
	 * Transform BusinessAccountDto to BusinessAccount
	 *
	 * @param dto Dto to be transformed
	 * @return The transformed BusinessAccount
	 */
	public static BusinessAccount fromDto(BusinessAccountDto dto) {
		if ( dto == null ) return null;
		BusinessAccount ent = new BusinessAccount();
		ent = TransformBase.fromDto(ent, dto);
		ent.setBio(StringUtils.trimWhitespace(dto.getBio()));
		ent.setPhone(StringUtils.trimWhitespace(dto.getPhone()));
		ent.setBirthday(dto.getBirthday());
		return ent;
	}

	/**
	 *
	 * @return
	 */
	public static BusinessAccountDto toDtoMin(BusinessAccount ent) {
		BusinessAccountDto dto = new BusinessAccountDto();
		return TransformBusinessAccount.toDtoMin(dto, ent);
	}

	/**
	 *
	 * @param dto
	 * @param ent
	 * @return
	 */
	public static BusinessAccountDto toDtoMin(BusinessAccountDto dto, BusinessAccount ent) {
		dto = TransformBase.toDto(dto, ent);
		dto.setStatus(ent.getStatus());
		dto.setBio(ent.getBio());
		dto.setPhone(ent.getPhone());
		dto.setBirthday(ent.getBirthday());
		if ( !ListUtils.isEmpty(ent.getUsers()) ) {
			User user = ent.getUsers().stream().findFirst().get();
			if ( user.getUserDetails() != null ) {
				dto.setFirstName(user.getUserDetails().getFirstName());
				dto.setLastName(user.getUserDetails().getLastName());
			}
		}
		if ( !ListUtils.isEmpty(ent.getPhotos()) ) {
			dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getTypeAssocs()) ) {
			dto.setTypes(ent.getTypeAssocs().stream().map(BusinessAccountTypeAssoc::getType).collect(Collectors.toList()));
		}
		return dto;
	}

	/**
	 *
	 * @return
	 */
	public static BusinessAccountDto toDto(BusinessAccount ent) {
		if ( ent == null ) return null;
		BusinessAccountDto dto = TransformBusinessAccount.toDtoMin(ent);
		if ( ent.getAvailabilityConfig() != null ) {
			dto.setRequireApproval(ent.getAvailabilityConfig().getRequireApproval());
		}
		if ( !ListUtils.isEmpty(ent.getLicences()) ) {
			dto.setLicences(new ArrayList<>(ent.getLicences()));
		}
		if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
			dto.setLanguages(new ArrayList<>(ent.getLanguages()));
		}
		if ( !ListUtils.isEmpty(ent.getAreaGroups()) ) {
			dto.setAreaGroups(ent.getAreaGroups().stream().map(TransformAreaGroup::toDto).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getCharacters()) ) {
			dto.setCharacters(new ArrayList<>(ent.getCharacters()));
		}
		if ( !ListUtils.isEmpty(ent.getPhotos()) ) {
			dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		}
		return dto;
	}

	/**
	 *
	 * @return
	 */
	public static BusinessAccountDto setDto(BusinessAccountDto dto, BusinessAccount ent) {
		dto = TransformBusinessAccount.toDtoMin(dto, ent);
		dto.setLicences(new ArrayList<>(ent.getLicences()));
		dto.setLanguages(new ArrayList<>(ent.getLanguages()));
		dto.setAreaGroups(ent.getAreaGroups().stream().map(TransformAreaGroup::toDto).collect(Collectors.toList()));
		dto.setCharacters(new ArrayList<>(ent.getCharacters()));
		return dto;
	}

	/**
	 *
	 * @param dto Dto from which to copy
	 * @param ent Entity to which to copy
	 */
	public static void copyFromDto(BusinessAccountDto dto, BusinessAccount ent) {
		if ( !StringUtils.isEmpty(dto.getBio()) ) ent.setBio(dto.getBio());
		if ( !StringUtils.isEmpty(dto.getPhone()) )ent.setPhone(dto.getPhone());
		if ( dto.getBirthday() != null ) ent.setBirthday(dto.getBirthday());
	}

	/**
	 *
	 * @param ent
	 */
	public static BusinessAccountDto toBookOverviewDto(BusinessAccount ent) {
		BusinessAccountDto dto = new BusinessAccountDto();
		dto.setRequireApproval(ent.getAvailabilityConfig().getRequireApproval());
		if ( !ListUtils.isEmpty(ent.getUsers()) ) {
			User user = ent.getUsers().stream().findFirst().get();
			if ( user.getUserDetails() != null ) {
				dto.setFirstName(user.getUserDetails().getFirstName());
				dto.setLastName(user.getUserDetails().getLastName());
			}
		}
		if ( !ListUtils.isEmpty(ent.getPhotos()) ) {
			dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getTypeAssocs()) ) {
			dto.setTypes(ent.getTypeAssocs().stream().map(BusinessAccountTypeAssoc::getType).collect(Collectors.toList()));
		}
		return dto;
	}
}
