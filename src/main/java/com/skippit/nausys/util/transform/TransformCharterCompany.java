package com.skippit.nausys.util.transform;

import com.skippit.dto.product.yacht.CharterCompanyDto;
import com.skippit.model.base.Status;
import com.skippit.nausys.model.CharterCompany;
import com.skippit.nausys.dto.NAUSYS_RestCharterCompany;
import com.skippit.nausys.util.transform.clone.TransformNssLocation;

public class TransformCharterCompany {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformCharterCompany() {}

    public static CharterCompany get(Long id) {
        return CharterCompany.builder()
                .nausysId(id)
                .build();
    }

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
                .country(TransformNssLocation.getCountry(dto.getCountryId()))
                .build();
    }

    public static CharterCompanyDto toDto(CharterCompany company) {
        return CharterCompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .companyName(company.getCompanyName())
                .address(company.getAddress())
                .city(company.getCity())
                .zip(company.getZip())
                .phone(company.getPhone())
                .fax(company.getFax())
                .mobile(company.getMobile())
                .vatcode(company.getVatcode())
                .web(company.getWeb())
                .email(company.getEmail())
                .pac(company.getPac())
                .country(TransformNssLocation.toDto(company.getCountry()))
                .build();
    }
}
