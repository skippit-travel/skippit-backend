package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestCharterCompany {
    private Long id;
    private String name;
    private String companyName;
    private String address;
    private String city;
    private String zip;
    private Long countryId;
    private String phone;
    private String fax;
    private String mobile;
    private String vatcode;
    private String web;
    private String email;
    private Boolean pac;
    private List<NAUSYS_RestBankAccount> bankAccounts;
}
