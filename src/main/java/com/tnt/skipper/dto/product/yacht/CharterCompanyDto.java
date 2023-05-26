package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.product.CountryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class CharterCompanyDto extends BaseModelDto {
    private String name;
    private String companyName;
    private String address;
    private String city;
    private String zip;
    private String phone;
    private String fax;
    private String mobile;
    private String vatcode;
    private String web;
    private String email;
    private Boolean pac;
    private CountryDto country;
}
