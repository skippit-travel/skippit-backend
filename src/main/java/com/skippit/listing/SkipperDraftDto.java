package com.skippit.listing;

import com.skippit.common.EntityRef;
import com.skippit.common.PhoneDto;
import com.skippit.company.CompanyUpdateDto;
import com.skippit.reference.LicenceType;
import com.skippit.skipper.CrewType;
import com.skippit.skipper.SkipperStep;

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
        List<EntityRef> regions,
        List<EntityRef> areaGroups,
        List<EntityRef> tags,
        CompanyUpdateDto company
) {
}
