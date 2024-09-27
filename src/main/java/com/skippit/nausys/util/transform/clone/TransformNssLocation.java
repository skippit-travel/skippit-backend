package com.skippit.nausys.util.transform.clone;

import com.skippit.dto.location.CountryDto;
import com.skippit.model.base.Status;
import com.skippit.nausys.dto.NAUSYS_RestCountry;
import com.skippit.nausys.dto.NAUSYS_RestLocation;
import com.skippit.nausys.dto.NAUSYS_RestRegion;
import com.skippit.nausys.model.NssCountry;
import com.skippit.nausys.model.NssLocation;
import com.skippit.nausys.model.NssRegion;
import com.skippit.nausys.util.transform.TransformTranslation;

public class TransformNssLocation {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformNssLocation() {}

    public static NssCountry getCountry(Long id) {
        return NssCountry.builder()
                .nausysId(id)
                .build();
    }

    public static NssRegion getRegion(Long id) {
        return NssRegion.builder()
                .nausysId(id)
                .build();
    }

    public static NssLocation getLocation(Long id) {
        return NssLocation.builder()
                .nausysId(id)
                .build();
    }

    public static NssCountry fromNausys(NAUSYS_RestCountry dto) {
        return NssCountry.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .code(dto.getCode())
                .code2(dto.getCode2())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static NssRegion fromNausys(NAUSYS_RestRegion dto) {
        return NssRegion.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .country(TransformNssLocation.getCountry(dto.getCountryId()))
                .build();
    }

    public static NssLocation fromNausys(NAUSYS_RestLocation dto) {
        return NssLocation.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .latitude(dto.getLat())
                .longitude(dto.getLon())
                .region(TransformNssLocation.getRegion(dto.getRegionId()))
                .build();
    }

    public static CountryDto toDto(NssCountry country) {
        return CountryDto.builder()
                .id(country.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(country.getName().getTextEN())
                .iso(country.getCode2())
                .build();
    }
}
