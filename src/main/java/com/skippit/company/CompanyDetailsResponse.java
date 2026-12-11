package com.skippit.company;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.PhoneResponse;
import com.skippit.common.Status;
import com.skippit.location.CountryTeaserResponse;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CompanyDetailsResponse(
        @NotNull Long id,
        @NotNull Status status,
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
