package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformBusinessAccount {

	// TODO: Maybe merge EditBusinessAccountDto with BusinessAccountDto

	/**
	 * Copy from EditBusinessAccountDto
	 *
	 * @param dto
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
	public static BusinessAccountDto toDto(BusinessAccount ent) {
		BusinessAccountDto dto = TransformBusinessAccount.toDtoMin(ent);
		dto.setLicences(ent.getLicences().stream().collect(Collectors.toList()));
		dto.setLanguages(ent.getLanguages().stream().collect(Collectors.toList()));
		dto.setWorkingAreas(ent.getWorkingAreas().stream().collect(Collectors.toList()));
		dto.setCharacters(ent.getCharacters().stream().collect(Collectors.toList()));
		dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		return dto;
	}

	/**
	 *
	 * @return
	 */
	public static BusinessAccountDto setDto(BusinessAccountDto dto, BusinessAccount ent) {
		dto = TransformBusinessAccount.setDtoMin(dto, ent);
		dto.setLicences(ent.getLicences().stream().collect(Collectors.toList()));
		dto.setLanguages(ent.getLanguages().stream().collect(Collectors.toList()));
		dto.setWorkingAreas(ent.getWorkingAreas().stream().collect(Collectors.toList()));
		dto.setCharacters(ent.getCharacters().stream().collect(Collectors.toList()));
		dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		return dto;
	}

	/**
	 *
	 * @return
	 */
	public static BusinessAccountDto toDtoMin(BusinessAccount ent) {
		BusinessAccountDto dto = new BusinessAccountDto();
		dto = TransformBase.toDto(dto, ent);
		dto.setBio(ent.getBio());
		dto.setPhone(ent.getPhone());
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(ent.getTypeAssocs().stream().map(ta -> ta.getType()).collect(Collectors.toList()));
		return dto;
	}

	public static BusinessAccountDto setDtoMin(BusinessAccountDto dto, BusinessAccount ent) {
		dto = TransformBase.toDto(dto, ent);
		dto.setBio(ent.getBio());
		dto.setPhone(ent.getPhone());
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(ent.getTypeAssocs().stream().map(ta -> ta.getType()).collect(Collectors.toList()));
		return dto;
	}

	public static BusinessAccountDto toDtoPublic(BusinessAccount ent) {
		BusinessAccountDto dto = new BusinessAccountDto();
		dto = TransformBase.toDto(dto, ent);
		dto.setBio(ent.getBio());
		dto.setPhone(ent.getPhone());
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(ent.getTypeAssocs().stream().map(ta -> ta.getType()).collect(Collectors.toList()));
		dto.setLicences(ent.getLicences().stream().collect(Collectors.toList()));
		dto.setLanguages(ent.getLanguages().stream().collect(Collectors.toList()));
		dto.setWorkingAreas(ent.getWorkingAreas().stream().collect(Collectors.toList()));
		dto.setCharacters(ent.getCharacters().stream().collect(Collectors.toList()));
		return dto;
	}

	public static void copyBasics(BusinessAccountDto dto, BusinessAccount ent) {
		ent.setBio(dto.getBio());
		ent.setPhone(dto.getPhone());
		ent.setBirthday(dto.getBirthday());
	}
}
