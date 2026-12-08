package com.skippit.dto.settings;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.dto.location.CountryTeaserResponse;
import com.skippit.dto.product.skipper.PhoneResponse;
import com.skippit.model.base.Status;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.service.file.storage.MediaUrls;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CompanyDetailsResponse(
        Long id,
        Status status,
        String registeredName,
        String brandName,
        CountryTeaserResponse country,
        String state,
        String city,
        String zip,
        String address,
        String address2,
        PhoneResponse phone,
        String email,
        String vatCode,
        String vatNumber,
        String directorName,
        String website,
        ImageResponse logo
) {
    public static CompanyDetailsResponse from(CompanyDetails company, MediaUrls mediaUrls) {
        return new CompanyDetailsResponse(
                company.getId(),
                company.getStatus(),
                company.getRegisteredName(),
                company.getBrandName(),
                CountryTeaserResponse.from(company.getCountry()),
                company.getState(),
                company.getCity(),
                company.getZip(),
                company.getAddress(),
                company.getAddress2(),
                PhoneResponse.from(company.getPhone()),
                company.getEmail(),
                company.getVatCode(),
                company.getVatNumber(),
                company.getDirectorName(),
                company.getWebsite(),
                ImageResponse.from(company.getLogo(), mediaUrls)
        );
    }
}
