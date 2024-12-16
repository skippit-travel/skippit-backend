package com.skippit.dto.location;

import com.skippit.dto.RestResponse;
import com.skippit.model.base.Translation;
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
public class AdminLocationDto extends LocationDto implements RestResponse {
    private Translation nameTranslations;
    private LocationMappingDto nausysLocationMapping;
}
