package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.CharterCompany;
import com.tnt.skipper.nausys.dto.NAUSYS_RestCharterCompany;

public class TransformCharterCompany {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformCharterCompany() {}

    public static CharterCompany fromNausys(NAUSYS_RestCharterCompany dto) {
        return CharterCompany.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName())
                .companyName(dto.getCompanyName())
                .address(dto.getAddress())
                .city(dto.getCity())
                .zip(dto.getZip())
                .phone(dto.getPhone())
                .fax(dto.getFax())
                .mobile(dto.getMobile())
                .vatcode(dto.getVatcode())
                .web(dto.getWeb())
                .email(dto.getEmail())
                .pac(dto.getPac())
                .countryId(dto.getCountryId())
                .build();
    }
}
