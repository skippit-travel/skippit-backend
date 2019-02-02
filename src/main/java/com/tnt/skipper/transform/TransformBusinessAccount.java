package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.account.business.EditBusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.base.BaseModel;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformBusinessAccount {

	/**
	 * Copy from EditBusinessAccountDto
	 *
	 * @param dto
	 */
	public static BusinessAccount fromDto(EditBusinessAccountDto dto) {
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
	public static EditBusinessAccountDto toDto(BusinessAccount ent) {
		EditBusinessAccountDto dto = TransformBusinessAccount.toDtoMin(ent);
		dto.setLicences(ent.getLicences().stream().map(BaseModel::getId).collect(Collectors.toList()));
		dto.setLanguages(ent.getLanguages().stream().map(BaseModel::getId).collect(Collectors.toList()));
		dto.setWorkingAreas(ent.getWorkingAreas().stream().map(BaseModel::getId).collect(Collectors.toList()));
		dto.setCharacters(ent.getCharacters().stream().map(BaseModel::getId).collect(Collectors.toList()));
		return dto;
	}

	/**
	 *
	 * @return
	 */
	public static EditBusinessAccountDto toDtoMin(BusinessAccount ent) {
		EditBusinessAccountDto dto = new EditBusinessAccountDto();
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
}
