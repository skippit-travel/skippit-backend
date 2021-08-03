package com.tnt.skipper.dto.commons;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.language.LanguageDto;
import com.tnt.skipper.dto.qualification.QualificationDto;
import com.tnt.skipper.model.account.AccountType;
import lombok.Data;

import java.util.List;

/**
 * @author TnT
 */
@Data
public class CommonsDto {
	private List<AccountType> businessAccountTypes;
	private List<QualificationDto> qualifications;
	private List<LanguageDto> languages;
	private List<AreaGroupDto> areaGroups;
	private List<TagDto> tags;
}