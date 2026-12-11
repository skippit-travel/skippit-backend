package com.skippit.location;

import com.skippit.common.EntityRef;
import com.skippit.common.HasEnglishText;
import com.skippit.common.HasId;
import com.skippit.common.Status;
import com.skippit.common.Translation;

public record AdminRegionDto(
        Status status,
        String code,
        @HasId(message = "region.country.id.null") EntityRef country,
        @HasEnglishText(message = "region.nameTranslations.textEN.null") Translation nameTranslations
) {
}
