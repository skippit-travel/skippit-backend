package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.validation.account.business.BusinessAccountBasicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountLicenceValidation;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class EditBusinessAccountDto extends BaseModelDto {

	@NotEmpty(message = "validation.error.types.null")
	private List<BusinessAccountType> types;

	@NotEmpty(message = "validation.error.firstName.null", groups = {BusinessAccountBasicsValidation.class})
	private String firstName;

	@NotEmpty(message = "validation.error.lastName.null", groups = {BusinessAccountBasicsValidation.class})
	private String lastName;

	@NotEmpty(message = "validation.error.bio.null", groups = {BusinessAccountBasicsValidation.class})
	private String bio;

	@NotEmpty(message = "validation.error.phone.null", groups = {BusinessAccountBasicsValidation.class})
	private String phone;

	@NotNull(message = "validation.error.birthday.null", groups = {BusinessAccountBasicsValidation.class})
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licences.null", groups = {BusinessAccountLicenceValidation.class})
	private List<Long> licences;

	@NotEmpty(message = "validation.error.languages.null")
	private List<Long> languages;

	@NotEmpty(message = "validation.error.workingAreas.null")
	private List<Long> workingAreas;

	@NotEmpty(message = "validation.error.characters.null")
	private List<Long> characters;

	private List<FileDto> photos;
}
