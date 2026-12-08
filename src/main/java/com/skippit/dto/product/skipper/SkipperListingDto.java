package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skippit.dto.area.AreaGroupDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.file.IFileDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.settings.CompanyDetailsDto;
import com.skippit.model.language.Language;
import com.skippit.model.product.skipper.SkipperStep;
import com.skippit.model.product.skipper.SkipperType;
import com.skippit.model.qualification.LicenceType;
import com.skippit.validation.constraints.IsAdult;
import com.skippit.validation.constraints.IsPhoneValid;
import com.skippit.validation.groups.product.skipper.*;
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

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SkipperListingDto extends BaseModelDto {
    @NotNull(message = "null", groups = { SkipperCreateStep1Validation.class, SkipperCreateStep2Validation.class, SkipperCreateStep3Validation.class })
    private SkipperStep step;

    @NotEmpty(message = "null", groups = SkipperCreateTypeValidation.class)
    private List<SkipperType> types;

    private String email;
    private String name;

    @Size(min = 2, message = "min", groups = SkipperCreateStep1Validation.class)
    @NotEmpty(message = "null", groups = SkipperCreateStep1Validation.class)
    private String firstName;

    @Size(min = 2, message = "min", groups = SkipperCreateStep1Validation.class)
    @NotEmpty(message = "null", groups = SkipperCreateStep1Validation.class)
    private String lastName;

    @Length(max = 1500, message = "max", groups = { SkipperCreateStep2Validation.class })
    @NotEmpty(message = "null", groups = { SkipperCreateStep2Validation.class })
    private String bio;

    @Valid
    @IsPhoneValid(groups = { SkipperCreateStep1Validation.class })
    private PhoneDto phone = new PhoneDto();

    @IsAdult(groups = { SkipperCreateStep1Validation.class })
    private LocalDate birthday;

    @NotEmpty(message = "null", groups = { SkipperCreateStep3Validation.class })
    private List<LicenceType> licenceTypes;

    @NotEmpty(message = "null", groups = { SkipperCreateStep3Validation.class })
    private List<SkipperQualificationDto> qualifications;

    @NotEmpty(message = "null", groups = { SkipperCreateStep1Validation.class })
    private List<Language> languages;

    @NotEmpty(message = "null", groups = { SkipperCreateStep2Validation.class })
    private List<RegionDto> regions;

    private List<AreaGroupDto> areaGroups;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private IFileDto cv;
    private List<TagDto> tags;

    @NotNull(message = "null", groups = { SkipperCreateStep2Validation.class })
    private ImageDto userPhoto;

    @NotEmpty(message = "null", groups = { SkipperCreateStep2Validation.class })
    private List<ImageDto> galleryPhotos;
    private Boolean requireApproval;

    @Valid
    @NotNull(message = "null", groups = { SkipperCreateStep4Validation.class })
    private CompanyDetailsDto company;

    private List<ImageDto> idPhotos;
}
