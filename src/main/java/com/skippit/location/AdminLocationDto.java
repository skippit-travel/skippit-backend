package com.skippit.location;

import com.skippit.common.EntityRef;
import com.skippit.common.HasEnglishText;
import com.skippit.common.HasId;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import jakarta.validation.Valid;

public record AdminLocationDto(
        Status status,
        String code,
        Float latitude,
        Float longitude,
        @HasId(message = "location.region.id.null") EntityRef region,
        @HasEnglishText(message = "location.nameTranslations.textEN.null") Translation nameTranslations,
        @Valid LocationMappingDto nausysLocationMapping
) {
}
