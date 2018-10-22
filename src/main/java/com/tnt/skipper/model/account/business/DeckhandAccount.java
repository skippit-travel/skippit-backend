package com.tnt.skipper.model.account.business;

import com.tnt.skipper.dto.account.business.DeckhandAccountDto;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 *
 * @author TnT
 *
 */
@Entity
@DiscriminatorValue("DECKHAND")
public class DeckhandAccount extends BusinessAccount {

	/**
	 * Constructor
	 *
	 */
	public DeckhandAccount() {}

	/**
	 * Constructor
	 *
	 * @param dto
	 */
	public DeckhandAccount(DeckhandAccountDto dto) {
		super(dto);
	}
}
