package com.skippit.location;

import com.skippit.common.HasEnglishText;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminCountryDto(
        Status status,
        @NotBlank(message = "country.iso.null") @Pattern(regexp = "[A-Za-z]{2}", message = "country.iso.invalid") String iso,
        String code,
        @HasEnglishText(message = "country.nameTranslations.textEN.null") Translation nameTranslations,
        Boolean marketEnabled
) {
}
