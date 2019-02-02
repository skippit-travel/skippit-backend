package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BusinessAccountDto extends BaseModelDto {
	private List<BusinessAccountType> types;
	private String firstName;
	private String lastName;
	private String bio;
	private String phone;
	private LocalDate birthday;
	private List<Licence> licences;
	private List<Language> languages;
	private List<WorkingArea> workingAreas;
	private List<Character> characters;
}
