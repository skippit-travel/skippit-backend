package com.tnt.skipper.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.product.crew.CrewType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.validation.age.IsAdult;
import com.tnt.skipper.validation.product.crew.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CrewListingDto extends BaseModelDto {

    @NotEmpty(message = "types.null", groups = { CrewCreateTypeValidation.class, CrewEditTypeValidation.class })
    private List<CrewType> types;

    private String email;
    private String name;

    @Size(min = 2, message = "firstName.min", groups = CrewCreatePersonalValidation.class)
    @NotEmpty(message = "firstName.null", groups = CrewCreatePersonalValidation.class)
    private String firstName;

    @Size(min = 2, message = "lastName.min", groups = CrewCreatePersonalValidation.class)
    @NotEmpty(message = "lastName.null", groups = CrewCreatePersonalValidation.class)
    private String lastName;

    @Length(max = 1500, message = "bio.max", groups = { CrewCreateProfileValidation.class, CrewEditProfileValidation.class, CrewEditBioValidation.class })
	@NotEmpty(message = "bio.null", groups = { CrewCreateProfileValidation.class, CrewEditProfileValidation.class, CrewEditBioValidation.class })
	private String bio;

	@NotNull(message = "phone.null", groups = { CrewCreatePersonalValidation.class, CrewEditPersonalValidation.class, CrewEditPhoneValidation.class })
	private PhoneDto phone = new PhoneDto();

	@IsAdult(message = "birthday.adult", groups = { CrewCreatePersonalValidation.class, CrewEditPersonalValidation.class, CrewEditBirthdateValidation.class })
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licenceTypes.null", groups = { CrewCreateLicenceValidation.class, CrewEditLicenceValidation.class })
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "validation.error.qualifications.null", groups = { CrewCreateLicenceValidation.class, CrewEditLicenceValidation.class })
	private List<CrewQualificationDto> qualifications;

	@NotEmpty(message = "languages.null", groups = { CrewCreatePersonalValidation.class, CrewEditPersonalValidation.class, CrewEditLanguagesValidation.class })
	private List<Language> languages;

	@NotEmpty(message = "areaGroups.null", groups = { CrewCreateProfileValidation.class, CrewEditProfileValidation.class, CrewEditAreasValidation.class })
	private List<AreaGroupDto> areaGroups;

	private FileDto cv;
    private List<TagDto> tags;
    private FileDto userPhoto;
	private List<FileDto> galleryPhotos;
    private Boolean requireApproval;
}
