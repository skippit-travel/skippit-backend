package com.skippit.dto.settings;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.dto.location.CountryDto;
import com.skippit.dto.product.skipper.PhoneDto;
import com.skippit.validation.constraints.IsPhoneValid;
import com.skippit.validation.groups.product.skipper.SkipperCreateStep4Validation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CompanyDetailsDto extends BaseModelDto {
    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String registeredName;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String brandName;

    @NotNull(message = "null", groups = { SkipperCreateStep4Validation.class })
    private CountryDto country;

    private String state;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String city;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String zip;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String address;

    private String address2;

    @Valid
    @IsPhoneValid(groups = { SkipperCreateStep4Validation.class })
    private PhoneDto phone;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String email;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String vatCode;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String vatNumber;

    @NotEmpty(message = "null", groups = { SkipperCreateStep4Validation.class })
    private String directorName;

    private String website;

    private ImageDto logo;
}
