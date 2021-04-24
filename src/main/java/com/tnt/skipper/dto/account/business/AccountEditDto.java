package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.qualification.QualificationDto;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.validation.account.*;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AccountEditDto {

	@Length(max = 1500, groups = {AccountEditBioValidation.class})
	@NotEmpty(message = "validation.error.bio.null", groups = {AccountEditBioValidation.class})
	private String bio;

	@NotEmpty(message = "validation.error.phone.null", groups = {AccountEditPhoneValidation.class})
	private PhoneDto phone = new PhoneDto();

	@NotNull(message = "validation.error.birthday.null", groups = {AccountEditBirthdateValidation.class})
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licenceTypes.null", groups = {AccountEditLicenceTypesValidation.class})
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "validation.error.qualifications.null", groups = {AccountEditQualificationsValidation.class})
	private List<QualificationDto> qualifications;

	@NotEmpty(message = "validation.error.languages.null", groups = {AccountEditLanguagesValidation.class})
	private List<Language> languages;

	@NotEmpty(message = "validation.error.areaGroups.null", groups = {AccountEditAreaGroupValidation.class})
	private List<AreaGroupDto> areaGroups;

	private List<TagDto> tags;
	private List<FileDto> licencePhotos;
	private List<FileDto> galleryPhotos;
}
