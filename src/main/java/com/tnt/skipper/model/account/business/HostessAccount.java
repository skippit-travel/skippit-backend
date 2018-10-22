package com.tnt.skipper.model.account.business;

import com.tnt.skipper.dto.account.business.HostessAccountDto;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 *
 * @author TnT
 *
 */
@Entity
@DiscriminatorValue("HOSTESS")
public class HostessAccount extends BusinessAccount {

	/**
	 * Constructor
	 *
	 */
	public HostessAccount() {}

	/**
	 * Constructor
	 *
	 * @param dto
	 */
	public HostessAccount(HostessAccountDto dto) {
		super(dto);
	}
}
