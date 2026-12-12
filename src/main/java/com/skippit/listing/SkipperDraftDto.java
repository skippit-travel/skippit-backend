package com.skippit.listing;

import com.skippit.common.EntityRef;
import com.skippit.common.PhoneDto;
import com.skippit.company.CompanyUpdateDto;
import com.skippit.location.GeoRef;
import com.skippit.reference.LicenceType;
import com.skippit.skipper.CrewType;
import com.skippit.skipper.SkipperStep;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

public record SkipperDraftDto(
        SkipperStep step,
        List<CrewType> types,
        String firstName,
        String lastName,
        String bio,
        PhoneDto phone,
        LocalDate birthday,
        List<LicenceType> licenceTypes,
        List<EntityRef> qualifications,
        List<EntityRef> languages,
        List<@Pattern(regexp = GeoRef.PATTERN) String> departureAreas,
        List<@Pattern(regexp = GeoRef.PATTERN) String> cruisingAreas,
        List<EntityRef> tags,
        CompanyUpdateDto company
) {
}
