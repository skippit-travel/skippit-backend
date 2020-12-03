package com.tnt.skipper.model.account;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@Embeddable
public class Legal implements Serializable {
	private static final long serialVersionUID = 1L;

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

//	@Column(name = "phone")
//	private String phone;

	@Column(name = "iban")
	private String iban;
}
