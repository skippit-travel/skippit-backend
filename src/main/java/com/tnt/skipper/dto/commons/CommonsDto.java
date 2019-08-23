package com.tnt.skipper.dto.commons;

import com.tnt.skipper.dto.account.business.BusinessAccountTypeDto;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import lombok.Data;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
public class CommonsDto {
	private List<BusinessAccountTypeDto> businessAccountTypes;
	private List<Licence> licences;
	private List<Language> languages;
	private List<Character> characters;
	private List<AreaGroup> areaGroups;
	private List<WorkingArea> workingAreas;
}