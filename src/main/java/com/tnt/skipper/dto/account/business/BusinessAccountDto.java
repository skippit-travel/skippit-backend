package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.validation.account.business.BusinessAccountBasicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountCharacteristicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountLicenceValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountPhotosValidation;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BusinessAccountDto extends BaseModelDto {

	private Status status = Status.PENDING;

	@Size(min = 2, message = "validation.error.firstName.short")
	@NotEmpty(message = "validation.error.firstName.null", groups = {BusinessAccountBasicsValidation.class})
	private String firstName;

	@Size(min = 2, message = "validation.error.lastName.short")
	@NotEmpty(message = "validation.error.lastName.null", groups = {BusinessAccountBasicsValidation.class})
	private String lastName;

	@NotEmpty(message = "validation.error.bio.null", groups = {BusinessAccountBasicsValidation.class})
	private String bio;

	@NotEmpty(message = "validation.error.phone.null", groups = {BusinessAccountBasicsValidation.class})
	private String phone;

	@NotNull(message = "validation.error.birthday.null", groups = {BusinessAccountBasicsValidation.class})
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.photos.null", groups = {BusinessAccountPhotosValidation.class})
	private List<FileDto> photos;

	@NotEmpty(message = "validation.error.licences.null", groups = {BusinessAccountLicenceValidation.class})
	private List<Licence> licences;

	@NotEmpty(message = "validation.error.types.null", groups = {BusinessAccountCharacteristicsValidation.class})
	private List<BusinessAccountType> types;

	@NotEmpty(message = "validation.error.languages.null", groups = {BusinessAccountCharacteristicsValidation.class})
	private List<Language> languages;

	@NotEmpty(message = "validation.error.areaGroups.null", groups = {BusinessAccountCharacteristicsValidation.class})
	private List<AreaGroupDto> areaGroups;

	@NotEmpty(message = "validation.error.characters.null")
	private List<Character> characters;

	private Boolean requireApproval;
	private Long eurocents;
}
