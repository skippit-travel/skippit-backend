package com.tnt.skipper.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.product.crew.CrewStep;
import com.tnt.skipper.model.product.crew.CrewType;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.validation.age.IsAdult;
import com.tnt.skipper.validation.product.crew.*;
import jakarta.validation.Valid;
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

    @NotNull(message = "step.null", groups = { CrewCreateStep1Validation.class, CrewCreateStep2Validation.class, CrewCreateStep3Validation.class })
    private CrewStep step;

    @NotEmpty(message = "types.null", groups = { CrewCreateTypeValidation.class, CrewEditTypeValidation.class })
    private List<CrewType> types;

    private String email;
    private String name;

    @Size(min = 2, message = "listing.crew.STEP_1.firstName.min", groups = CrewCreateStep1Validation.class)
    @NotEmpty(message = "listing.crew.STEP_1.firstName.null", groups = CrewCreateStep1Validation.class)
    private String firstName;

    @Size(min = 2, message = "listing.crew.STEP_1.lastName.min", groups = CrewCreateStep1Validation.class)
    @NotEmpty(message = "listing.crew.STEP_1.lastName.null", groups = CrewCreateStep1Validation.class)
    private String lastName;

    @Length(max = 1500, message = "listing.crew.STEP_2.bio.max", groups = { CrewCreateStep2Validation.class, CrewEditBioValidation.class })
	@NotEmpty(message = "listing.crew.STEP_2.bio.null", groups = { CrewCreateStep2Validation.class, CrewEditBioValidation.class })
	private String bio;

    @Valid
	@NotNull(message = "listing.crew.STEP_1.phone.null", groups = { CrewCreateStep1Validation.class, CrewEditPhoneValidation.class })
	private PhoneDto phone = new PhoneDto();

	@IsAdult(message = "listing.crew.STEP_1.not.adult", groups = { CrewCreateStep1Validation.class, CrewEditBirthdateValidation.class })
	private LocalDate birthday;

	@NotEmpty(message = "listing.crew.STEP_3.licenceTypes.null", groups = { CrewCreateStep3Validation.class })
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "listing.crew.STEP_3.qualifications.null", groups = { CrewCreateStep3Validation.class })
	private List<CrewQualificationDto> qualifications;

	@NotEmpty(message = "listing.crew.STEP_1.languages.null", groups = { CrewCreateStep1Validation.class, CrewEditLanguagesValidation.class })
	private List<Language> languages;

	@NotEmpty(message = "listing.crew.STEP_2.areaGroups.null", groups = { CrewCreateStep2Validation.class, CrewEditAreasValidation.class })
	private List<AreaGroupDto> areaGroups;

	private FileDto cv;
    private List<TagDto> tags;

    @NotNull(message = "listing.crew.STEP_2.userPhoto.null", groups = { CrewCreateStep2Validation.class })
    private FileDto userPhoto;

    @NotEmpty(message = "listing.crew.STEP_2.galleryPhotos.null", groups = { CrewCreateStep2Validation.class })
	private List<FileDto> galleryPhotos;
    private Boolean requireApproval;
}
