package com.tnt.skipper.model.account.business;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 *
 * @author TnT
 *
 */
@Data
@Embeddable
public class Legal {

	@Column(name = "company_name")
	private String companyName;

	@Column(name = "activity")
	private String activity;

	@Column(name = "taxpayer_id")
	private String taxpayerId; // ΑΦΜ

	@Column(name = "tax_authority")
	private String taxAuthority; // ΔΟΥ

	@Column(name = "address")
	private String address;

	@Column(name = "phone")
	private String phone;

	@Column(name = "iban")
	private String iban;
}
