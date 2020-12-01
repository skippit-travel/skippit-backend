package com.tnt.skipper.dto.account.business;

import lombok.Data;

import java.io.Serializable;

@Data
public class LegalDto implements Serializable {
	private static final long serialVersionUID = 1L;
	private String companyName;
	private String activity;
	private String taxpayerId; // ΑΦΜ
	private String taxAuthority; // ΔΟΥ
	private String address;
	private String phone;
	private String iban;
}
