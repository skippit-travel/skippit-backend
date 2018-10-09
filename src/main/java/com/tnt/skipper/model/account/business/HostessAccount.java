package com.tnt.skipper.model.account.business;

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
}
