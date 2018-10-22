package com.tnt.skipper.dto.account.business;

import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class SkipperAccountDto extends BusinessAccountDto {

	@NotEmpty(message = "validation.error.licences.null")
	private List<Long> licences;

	public List<Long> getLicences() {
		return licences;
	}

	public void setLicences(List<Long> licences) {
		this.licences = licences;
	}
}
