package com.tnt.skipper.model.account.business;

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
}
