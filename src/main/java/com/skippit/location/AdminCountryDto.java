package com.skippit.location;

import com.skippit.common.HasEnglishText;
import com.skippit.common.Translation;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AdminCountryDto extends CountryDto {
    @HasEnglishText(message = "country.nameTranslations.textEN.null")
    private Translation nameTranslations;

    @Override
    @NotNull(message = "country.id.null", groups = AdminUpdateValidation.class)
    public Long getId() {
        return super.getId();
    }
}
