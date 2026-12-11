package com.skippit.location;

import com.skippit.common.HasEnglishText;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotBlank;

public record AdminCountryDto(
        Status status,
        @NotBlank(message = "country.iso.null") String iso,
        String code,
        @HasEnglishText(message = "country.nameTranslations.textEN.null") Translation nameTranslations
) {
}
