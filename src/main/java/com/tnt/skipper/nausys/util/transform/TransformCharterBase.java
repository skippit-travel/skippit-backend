package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.CharterBaseDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.CharterBase;
import com.tnt.skipper.nausys.dto.NAUSYS_RestCharterBase;

public class TransformCharterBase {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformCharterBase() {}

    public static CharterBase get(Long id) {
        return CharterBase.builder()
                .nausysId(id)
                .build();
    }

    public static CharterBase fromNausys(NAUSYS_RestCharterBase dto) {
        return CharterBase.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .checkInTime(dto.getCheckInTime())
                .checkOutTime(dto.getCheckOutTime())
                .lat(dto.getLat())
                .lon(dto.getLon())
                .baseManagerId(dto.getBaseManagerId())
                .domainId(dto.getDomainId())
                .secondaryBase(dto.getSecondaryBase())
                .disabled(dto.getDisabled())
                .location(TransformLocation.getLocation(dto.getLocationId()))
                .company(TransformCharterCompany.get(dto.getCompanyId()))
                .build();
    }

    public static CharterBaseDto toDto(CharterBase base) {
        return CharterBaseDto.builder()
                .id(base.getId())
                .lat(base.getLat())
                .lon(base.getLon())
                .location(TransformLocation.toDto(base.getLocation()))
                .build();
    }
}
