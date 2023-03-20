package com.tnt.skipper.dto.business.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.validation.account.ProfileCreateBasicsValidation;
import com.tnt.skipper.validation.account.ProfileCreateDetailsValidation;
import com.tnt.skipper.validation.account.ProfileCreateLicenceValidation;
import com.tnt.skipper.validation.age.IsAdult;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProfileCreateDto extends BaseModelDto {

	@NotEmpty(message = "validation.error.bio.null", groups = ProfileCreateBasicsValidation.class)
	private String bio;

	@NotNull(message = "validation.error.phone.null", groups = ProfileCreateBasicsValidation.class)
	private PhoneDto phone = new PhoneDto();

	@IsAdult(groups = ProfileCreateBasicsValidation.class)
//	@NotNull(message = "validation.error.birthday.null", groups = ProfileCreateBasicsValidation.class)
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licenceTypes.null", groups = ProfileCreateLicenceValidation.class)
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "validation.error.qualifications.null", groups = ProfileCreateLicenceValidation.class)
	private List<ProfileQualificationDto> qualifications;

	@NotEmpty(message = "validation.error.types.null", groups = ProfileCreateDetailsValidation.class)
	private List<AccountType> types;

	@NotEmpty(message = "validation.error.languages.null", groups = ProfileCreateDetailsValidation.class)
	private List<Language> languages;

	@NotEmpty(message = "validation.error.areaGroups.null", groups = ProfileCreateDetailsValidation.class)
	private List<AreaGroupDto> areaGroups;

	private List<TagDto> tags;

	private FileDto cv;

	@NotEmpty(message = "validation.error.licencePhotos.null", groups = ProfileCreateLicenceValidation.class)
	private List<FileDto> licencePhotos;

	private List<FileDto> galleryPhotos;
}
