package com.skippit.nausys.util.transform;

import com.skippit.model.base.Status;
import com.skippit.nausys.dto.NAUSYS_RestCharterBase;
import com.skippit.nausys.model.CharterBase;
import com.skippit.nausys.util.transform.clone.TransformNssLocation;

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
                .latitude(dto.getLat())
                .longitude(dto.getLon())
                .baseManagerId(dto.getBaseManagerId())
                .domainId(dto.getDomainId())
                .secondaryBase(dto.getSecondaryBase())
                .disabled(dto.getDisabled())
                .location(TransformNssLocation.getLocation(dto.getLocationId()))
                .company(TransformCharterCompany.get(dto.getCompanyId()))
                .build();
    }
}
