package com.tnt.skipper.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestBankAccount {
    private String bankName;
    private String bankAddress;
    private String accountNumber;
    private String swift;
    private String iban;
    private String sepa;
}
