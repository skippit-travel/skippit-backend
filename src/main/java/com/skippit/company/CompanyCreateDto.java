package com.skippit.company;

import com.skippit.common.EntityRef;
import com.skippit.common.PhoneDto;
import jakarta.validation.Valid;
import lombok.Data;

@Data
public class CompanyCreateDto {
    private String registeredName;
    private String brandName;
    private EntityRef country;
    private String state;
    private String city;
    private String zip;
    private String address;
    private String address2;

    @Valid
    private PhoneDto phone;

    private String email;
    private String vatCode;
    private String vatNumber;
    private String directorName;
    private String website;
}
