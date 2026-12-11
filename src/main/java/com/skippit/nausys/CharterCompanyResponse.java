package com.skippit.nausys;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CharterCompanyResponse(String name, String phone, String email) {
    public static CharterCompanyResponse from(NssCharterCompany company) {
        if (company == null) return null;
        return new CharterCompanyResponse(company.getName(), company.getPhone(), company.getEmail());
    }
}
