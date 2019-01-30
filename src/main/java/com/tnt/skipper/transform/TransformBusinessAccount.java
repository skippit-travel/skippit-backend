package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.base.BaseModel;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformBusinessAccount {

	/**
	 * Copy from BusinessAccountDto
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
	public static BusinessAccountDto toDtoMin(BusinessAccount ent) {
		BusinessAccountDto dto = new BusinessAccountDto();
		dto = TransformBase.toDto(dto, ent);
		dto.setBio(ent.getBio());
		dto.setPhone(ent.getPhone());
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(ent.getTypeAssocs().stream().map(ta -> ta.getType()).collect(Collectors.toList()));
		return dto;
	}
}
