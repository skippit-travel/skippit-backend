package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.area.AreaGroupDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.file.IFileDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.settings.CompanyDetailsDto;
import com.skippit.model.language.Language;
import com.skippit.model.product.crew.CrewStep;
import com.skippit.model.product.crew.CrewType;
import com.skippit.model.qualification.LicenceType;
import com.skippit.validation.constraints.IsAdult;
import com.skippit.validation.constraints.IsPhoneValid;
import com.skippit.validation.groups.product.crew.*;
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

    @NotNull(message = "null", groups = { CrewCreateStep1Validation.class, CrewCreateStep2Validation.class, CrewCreateStep3Validation.class })
    private CrewStep step;

    @NotEmpty(message = "null", groups = { CrewCreateTypeValidation.class, CrewEditTypeValidation.class })
    private List<CrewType> types;

    private String email;
    private String name;

    @Size(min = 2, message = "min", groups = CrewCreateStep1Validation.class)
    @NotEmpty(message = "null", groups = CrewCreateStep1Validation.class)
    private String firstName;

    @Size(min = 2, message = "min", groups = CrewCreateStep1Validation.class)
    @NotEmpty(message = "null", groups = CrewCreateStep1Validation.class)
    private String lastName;

    @Length(max = 1500, message = "max", groups = { CrewCreateStep2Validation.class, CrewEditBioValidation.class })
	@NotEmpty(message = "null", groups = { CrewCreateStep2Validation.class, CrewEditBioValidation.class })
	private String bio;

    @Valid
    @IsPhoneValid(groups = { CrewCreateStep1Validation.class, CrewEditPhoneValidation.class })
	private PhoneDto phone = new PhoneDto();

	@IsAdult(groups = { CrewCreateStep1Validation.class, CrewEditBirthdateValidation.class })
	private LocalDate birthday;

	@NotEmpty(message = "null", groups = { CrewCreateStep3Validation.class })
	private List<LicenceType> licenceTypes;

	@NotEmpty(message = "null", groups = { CrewCreateStep3Validation.class })
	private List<CrewQualificationDto> qualifications;

	@NotEmpty(message = "null", groups = { CrewCreateStep1Validation.class, CrewEditLanguagesValidation.class })
	private List<Language> languages;

    @NotEmpty(message = "null", groups = { CrewCreateStep2Validation.class, CrewEditRegionsValidation.class })
    private List<RegionDto> regions;

//	@NotEmpty(message = "null", groups = { CrewCreateStep2Validation.class, CrewEditRegionsValidation.class })
	private List<AreaGroupDto> areaGroups;

	private IFileDto cv;
    private List<TagDto> tags;

    @NotNull(message = "null", groups = { CrewCreateStep2Validation.class })
    private ImageDto userPhoto;

    @NotEmpty(message = "null", groups = { CrewCreateStep2Validation.class })
	private List<ImageDto> galleryPhotos;
    private Boolean requireApproval;

    @Valid
    @NotNull(message = "null", groups = { CrewCreateStep4Validation.class })
    private CompanyDetailsDto company;

    // Admin only
    private List<ImageDto> idPhotos;
}
