package com.skippit.dto.location;

import com.skippit.model.base.Translation;
import jakarta.validation.Valid;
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
public class AdminLocationDto extends LocationDto {

    @Valid
    @NotNull
    private Translation nameTranslations;

    @Valid
    private LocationMappingDto nausysLocationMapping;
}
