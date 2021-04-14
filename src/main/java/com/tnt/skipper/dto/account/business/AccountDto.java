package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.qualification.QualificationDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.validation.account.AccountBasicsValidation;
import com.tnt.skipper.validation.account.AccountCharacteristicsValidation;
import com.tnt.skipper.validation.account.AccountLicenceValidation;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AccountDto extends BaseModelDto {

	private Status status = Status.PENDING;

	private String name;

	@NotEmpty(message = "validation.error.bio.null", groups = {AccountBasicsValidation.class})
	private String bio;

	@NotEmpty(message = "validation.error.phone.null", groups = {AccountBasicsValidation.class})
	private PhoneDto phone = new PhoneDto();

	@NotNull(message = "validation.error.birthday.null", groups = {AccountBasicsValidation.class})
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licenceTypes.null", groups = {AccountLicenceValidation.class})
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "validation.error.qualifications.null", groups = {AccountBasicsValidation.class})
	private List<QualificationDto> qualifications;

	@NotEmpty(message = "validation.error.types.null", groups = {AccountCharacteristicsValidation.class})
	private List<AccountType> types;

	@NotEmpty(message = "validation.error.languages.null", groups = {AccountCharacteristicsValidation.class})
	private List<Language> languages;

	@NotEmpty(message = "validation.error.areaGroups.null", groups = {AccountCharacteristicsValidation.class})
	private List<AreaGroupDto> areaGroups;

	private List<TagDto> tags;

	private FileDto cv;
	private List<FileDto> licencePhotos;
	private List<FileDto> galleryPhotos;

	private Boolean requireApproval;
	private Long eurocents;
}
