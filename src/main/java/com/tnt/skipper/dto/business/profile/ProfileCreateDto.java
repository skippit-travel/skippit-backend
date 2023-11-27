package com.tnt.skipper.dto.business.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.validation.account.*;
import com.tnt.skipper.validation.age.IsAdult;
import jakarta.validation.constraints.Size;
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

    @Size(min = 2, message = "validation.error.firstName.min", groups = CrewListingPersonalValidation.class)
    @NotEmpty(message = "validation.error.firstName.null", groups = CrewListingPersonalValidation.class)
    private String firstName;

    @Size(min = 2, message = "validation.error.lastName.min", groups = CrewListingPersonalValidation.class)
    @NotEmpty(message = "validation.error.lastName.null", groups = CrewListingPersonalValidation.class)
    private String lastName;

	@NotEmpty(message = "validation.error.bio.null", groups = CrewListingProfileValidation.class)
	private String bio;

	@NotNull(message = "validation.error.phone.null", groups = CrewListingPersonalValidation.class)
	private PhoneDto phone = new PhoneDto();

	@IsAdult(groups = CrewListingPersonalValidation.class)
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licenceTypes.null", groups = CrewListingLicenceValidation.class)
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "validation.error.qualifications.null", groups = CrewListingLicenceValidation.class)
	private List<ProfileQualificationDto> qualifications;

	@NotEmpty(message = "validation.error.types.null", groups = CrewListingTypeValidation.class)
	private List<AccountType> types;

	@NotEmpty(message = "validation.error.languages.null", groups = CrewListingPersonalValidation.class)
	private List<Language> languages;

	@NotEmpty(message = "validation.error.areaGroups.null", groups = CrewListingProfileValidation.class)
	private List<AreaGroupDto> areaGroups;

	private List<TagDto> tags;

	private FileDto cv;

    private FileDto userPhoto;
	private List<FileDto> galleryPhotos;
}
