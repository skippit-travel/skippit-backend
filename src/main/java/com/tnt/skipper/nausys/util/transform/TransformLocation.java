package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.CountryDto;
import com.tnt.skipper.dto.product.LocationDto;
import com.tnt.skipper.dto.product.RegionDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.yacht.Country;
import com.tnt.skipper.model.product.yacht.Location;
import com.tnt.skipper.model.product.yacht.Region;
import com.tnt.skipper.nausys.dto.NAUSYS_RestCountry;
import com.tnt.skipper.nausys.dto.NAUSYS_RestLocation;
import com.tnt.skipper.nausys.dto.NAUSYS_RestRegion;

public class TransformLocation {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformLocation() {}

    public static Country getCountry(Long id) {
        return Country.builder()
                .nausysId(id)
                .build();
    }

    public static Region getRegion(Long id) {
        return Region.builder()
                .nausysId(id)
                .build();
    }

    public static Location getLocation(Long id) {
        return Location.builder()
                .nausysId(id)
                .build();
    }

    public static Country fromNausys(NAUSYS_RestCountry dto) {
        return Country.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .code(dto.getCode())
                .code2(dto.getCode2())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static Region fromNausys(NAUSYS_RestRegion dto) {
        return Region.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .country(TransformLocation.getCountry(dto.getCountryId()))
                .build();
    }

    public static Location fromNausys(NAUSYS_RestLocation dto) {
        return Location.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .latitude(dto.getLat())
                .longitude(dto.getLon())
                .region(TransformLocation.getRegion(dto.getRegionId()))
                .build();
    }

    public static CountryDto toDto(Country country) {
        return CountryDto.builder()
                .id(country.getId())
                .name(country.getName().getTextEN())
                .code(country.getCode())
                .code2(country.getCode2())
                .build();
    }

    public static RegionDto toDto(Region region) {
        return RegionDto.builder()
                .id(region.getId())
                .name(region.getName().getTextEN())
                .country(TransformLocation.toDto(region.getCountry()))
                .build();
    }

    public static LocationDto toDto(Location location) {
        return LocationDto.builder()
                .id(location.getId())
                .name(location.getName().getTextEN())
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .region(TransformLocation.toDto(location.getRegion()))
                .build();
    }
}
