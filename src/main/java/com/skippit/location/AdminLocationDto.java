package com.skippit.location;

import com.skippit.common.HasEnglishText;
import com.skippit.common.Translation;
import jakarta.validation.Valid;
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
public class AdminLocationDto extends LocationDto {
    @HasEnglishText(message = "location.nameTranslations.textEN.null")
    private Translation nameTranslations;

    @Valid
    private LocationMappingDto nausysLocationMapping;
}
